#!/usr/bin/env python3
"""
PlantPal Model Training Script
MobileNetV2 Transfer Learning for Foliar Plant Disease & Pest Classification
Targets: Tomato, Potato, Pepper classes (17 total classes)
Outputs:
  - ml/export/plant_detector.tflite (Float16 quantized, metadata-free, softmax output)
  - ml/export/labels.txt
"""

import os
import sys
import argparse
import numpy as np

def build_and_train(dataset_dir="dataset", output_dir="ml/export", epochs=20, batch_size=32):
    print("=" * 60)
    print("PlantPal: MobileNetV2 Transfer Learning Pipeline")
    print("=" * 60)

    try:
        import tensorflow as tf
        from tensorflow.keras import layers, models
        from sklearn.metrics import classification_report, confusion_matrix
    except ImportError:
        print("[ERROR] TensorFlow / Scikit-Learn not installed.")
        print("Please install requirements: pip install -r ml/requirements.txt")
        sys.exit(1)

    os.makedirs(output_dir, exist_ok=True)
    img_size = (224, 224)

    # 1. Dataset loading with stratified split & data augmentation
    print(f"[1/5] Scanning dataset at: {dataset_dir}")
    train_ds = tf.keras.utils.image_dataset_from_directory(
        dataset_dir,
        validation_split=0.2,
        subset="training",
        seed=42,
        image_size=img_size,
        batch_size=batch_size,
        label_mode="categorical"
    )

    val_ds = tf.keras.utils.image_dataset_from_directory(
        dataset_dir,
        validation_split=0.2,
        subset="validation",
        seed=42,
        image_size=img_size,
        batch_size=batch_size,
        label_mode="categorical"
    )

    class_names = train_ds.class_names
    num_classes = len(class_names)
    print(f"Found {num_classes} classes: {class_names}")

    # Export labels.txt in exact softmax order
    labels_path = os.path.join(output_dir, "labels.txt")
    with open(labels_path, "w") as f:
        for name in class_names:
            f.write(f"{name}\n")
    print(f"[+] Saved softmax class mapping to {labels_path}")

    # Data augmentation pipeline (flip, rotate, zoom, contrast)
    data_augmentation = tf.keras.Sequential([
        layers.RandomFlip("horizontal_and_vertical"),
        layers.RandomRotation(0.2),
        layers.RandomZoom(0.15),
        layers.RandomContrast(0.2)
    ], name="data_augmentation")

    # 2. Base Model: MobileNetV2 pretrained on ImageNet
    print("[2/5] Initializing MobileNetV2 backbone (224x224x3)...")
    base_model = tf.keras.applications.MobileNetV2(
        input_shape=(224, 224, 3),
        include_top=False,
        weights="imagenet"
    )
    base_model.trainable = False

    # 3. Model Architecture with Dropout & Softmax Output
    inputs = tf.keras.Input(shape=(224, 224, 3), name="input_image")
    x = data_augmentation(inputs)
    x = tf.keras.applications.mobilenet_v2.preprocess_input(x)
    x = base_model(x, training=False)
    x = layers.GlobalAveragePooling2D()(x)
    x = layers.BatchNormalization()(x)
    x = layers.Dropout(0.3)(x)
    x = layers.Dense(256, activation="relu")(x)
    x = layers.Dropout(0.2)(x)
    outputs = layers.Dense(num_classes, activation="softmax", name="probabilities")(x)

    model = tf.keras.Model(inputs, outputs, name="PlantPal_MobileNetV2")
    model.compile(
        optimizer=tf.keras.optimizers.Adam(learning_rate=1e-3),
        loss="categorical_crossentropy",
        metrics=["accuracy"]
    )
    model.summary()

    # 4. Training with Early Stopping
    callbacks = [
        tf.keras.callbacks.EarlyStopping(monitor="val_accuracy", patience=5, restore_best_weights=True),
        tf.keras.callbacks.ReduceLROnPlateau(monitor="val_loss", factor=0.5, patience=2)
    ]

    print("[3/5] Starting Phase 1 Training (Feature Extractor Frozen)...")
    model.fit(train_ds, validation_data=val_ds, epochs=epochs, callbacks=callbacks)

    # Fine-Tuning: Unfreeze top layers of MobileNetV2
    print("[4/5] Fine-tuning top 30 layers of MobileNetV2...")
    base_model.trainable = True
    for layer in base_model.layers[:-30]:
        layer.trainable = False

    model.compile(
        optimizer=tf.keras.optimizers.Adam(learning_rate=1e-5),
        loss="categorical_crossentropy",
        metrics=["accuracy"]
    )
    model.fit(train_ds, validation_data=val_ds, epochs=10, callbacks=callbacks)

    # 5. Model Conversion to TFLite with Float16 Quantization
    print("[5/5] Quantizing and exporting to TensorFlow Lite (Float16)...")
    converter = tf.lite.TFLiteConverter.from_keras_model(model)
    converter.optimizations = [tf.lite.Optimize.DEFAULT]
    converter.target_spec.supported_types = [tf.float16]

    tflite_model = converter.convert()
    tflite_path = os.path.join(output_dir, "plant_detector.tflite")
    with open(tflite_path, "wb") as f:
        f.write(tflite_model)

    print(f"[✓] Complete! Exported TFLite model to: {tflite_path} ({len(tflite_model) / (1024*1024):.2f} MB)")
    print(f"[✓] Class labels exported to: {labels_path}")

if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Train PlantPal MobileNetV2 Model")
    parser.add_argument("--dataset", default="dataset", help="Path to training dataset folder")
    parser.add_argument("--output", default="ml/export", help="Output directory for TFLite and labels")
    parser.add_argument("--epochs", type=int, default=20, help="Number of training epochs")
    args = parser.parse_args()

    build_and_train(args.dataset, args.output, args.epochs)
