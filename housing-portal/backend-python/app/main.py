from fastapi import FastAPI, HTTPException, UploadFile, File
from fastapi.middleware.cors import CORSMiddleware
import numpy as np
import pandas as pd
from typing import List, Union, Optional
import joblib
import os
from pathlib import Path
import json

from app.schemas import (
    PredictionRequest,
    PredictionResponse,
    BatchPredictionRequest,
    BatchPredictionResponse,
    ModelInfoResponse,
    HealthResponse,
    TrainResponse,
    FeatureImportanceResponse
)
from app.models import HousingPriceModel
from app.utils import load_model, train_model_from_excel

app = FastAPI(
    title="Housing Price Prediction API",
    description="API for predicting housing prices based on Excel dataset features",
    version="2.0.0"
)

# CORS middleware
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Global model instance
model = None
model_path = "models/housing_model.joblib"


@app.on_event("startup")
async def startup_event():
    """Load the model on startup"""
    global model
    try:
        model = load_model(model_path)
        print(f"✅ Model loaded successfully from {model_path}")
    except Exception as e:
        print(f"⚠️ Warning: Could not load model on startup: {e}")
        print("ℹ️ Training a dummy model for demonstration...")
        model = HousingPriceModel()
        model.train_dummy()
        print("✅ Dummy model created successfully")


@app.get("/", tags=["Root"])
async def root():
    """Root endpoint with API information"""
    return {
        "message": "Housing Price Prediction API",
        "version": "2.0.0",
        "docs": "/docs",
        "redoc": "/redoc",
        "features": model.get_feature_names() if model else []
    }


@app.get("/health", response_model=HealthResponse, tags=["Health"])
async def health_check():
    """Health check endpoint"""
    return HealthResponse(
        status="healthy",
        model_loaded=model is not None,
        model_trained=model.is_trained if model else False,
        feature_count=len(model.get_feature_names()) if model else 0
    )


@app.post("/predict", response_model=Union[PredictionResponse, BatchPredictionResponse], tags=["Prediction"])
async def predict(request: PredictionRequest):
    """
    Predict housing prices for single or multiple samples

    - **Single prediction**: Send a single feature vector
    - **Batch prediction**: Send a list of feature vectors
    """
    global model

    if model is None:
        raise HTTPException(status_code=503, detail="Model not loaded")

    try:
        # Check if it's a batch request
        if isinstance(request.features, list) and len(request.features) > 0:
            # Check if first element is a list (batch) or not (single)
            if isinstance(request.features[0], list):
                # Batch prediction
                predictions = model.predict_batch(request.features)
                return BatchPredictionResponse(
                    predictions=predictions.tolist(),
                    count=len(predictions)
                )
            else:
                # Single sample with multiple features
                prediction = model.predict(request.features)
                return PredictionResponse(
                    prediction=float(prediction),
                    features=request.features
                )
        else:
            # Single prediction
            prediction = model.predict(request.features)
            return PredictionResponse(
                prediction=float(prediction),
                features=request.features
            )

    except ValueError as e:
        raise HTTPException(status_code=400, detail=f"Invalid input: {str(e)}")
    except Exception as e:
        raise HTTPException(status_code=400, detail=str(e))


@app.get("/model-info", response_model=ModelInfoResponse, tags=["Model"])
async def model_info():
    """Get model coefficients and performance metrics"""
    global model

    if model is None:
        raise HTTPException(status_code=503, detail="Model not loaded")

    try:
        info = model.get_model_info()
        return ModelInfoResponse(**info)
    except Exception as e:
        raise HTTPException(status_code=400, detail=str(e))


@app.get("/feature-names", tags=["Model"])
async def get_feature_names():
    """Get the list of feature names expected by the model"""
    global model

    if model is None:
        raise HTTPException(status_code=503, detail="Model not loaded")

    return {
        "features": model.get_feature_names(),
        "count": len(model.get_feature_names())
    }


@app.get("/feature-importance", response_model=FeatureImportanceResponse, tags=["Model"])
async def get_feature_importance():
    """
    Get feature importance/coefficients with descriptions

    Returns the coefficients for each feature, indicating their impact on the prediction
    """
    global model

    if model is None:
        raise HTTPException(status_code=503, detail="Model not loaded")

    try:
        info = model.get_model_info()

        feature_importance = []
        for i, feature in enumerate(info['feature_names']):
            feature_importance.append({
                "feature": feature,
                "coefficient": info['coefficients'][i],
                "absolute_importance": abs(info['coefficients'][i])
            })

        # Sort by absolute importance
        feature_importance.sort(key=lambda x: x['absolute_importance'], reverse=True)

        return FeatureImportanceResponse(
            features=feature_importance,
            total_features=len(feature_importance)
        )
    except Exception as e:
        raise HTTPException(status_code=400, detail=str(e))


@app.post("/train", response_model=TrainResponse, tags=["Training"])
async def train_model(
        target_column: Optional[str] = None,
        test_size: float = 0.2,
        random_state: int = 42
):
    """
    Train a new model using the Excel dataset

    - **target_column**: Name of the target column (auto-detected if not provided)
    - **test_size**: Proportion of data to use for testing (default: 0.2)
    - **random_state**: Random seed for reproducibility (default: 42)
    """
    global model

    try:
        # Train model from Excel
        model, metrics = train_model_from_excel(
            data_path="data/housing.xlsx",
            target_column=target_column,
            test_size=test_size,
            random_state=random_state
        )

        # Save the trained model
        os.makedirs(os.path.dirname(model_path), exist_ok=True)
        model.save(model_path)

        return TrainResponse(
            message="Model trained successfully",
            metrics=metrics,
            feature_count=len(model.get_feature_names()),
            training_samples=metrics.get('training_samples', 0),
            test_samples=metrics.get('test_samples', 0)
        )
    except FileNotFoundError:
        raise HTTPException(
            status_code=404,
            detail="Dataset not found. Please ensure 'data/housing.xlsx' exists"
        )
    except Exception as e:
        raise HTTPException(status_code=400, detail=f"Training failed: {str(e)}")


@app.post("/upload-data", tags=["Training"])
async def upload_data(file: UploadFile = File(...)):
    """
    Upload an Excel file to use as the dataset

    Supported formats: .xlsx, .xls
    """
    if not file.filename.endswith(('.xlsx', '.xls')):
        raise HTTPException(status_code=400, detail="Only Excel files (.xlsx, .xls) are supported")

    try:
        # Save the uploaded file
        data_dir = Path("data")
        data_dir.mkdir(exist_ok=True)

        file_path = data_dir / "housing.xlsx"
        with open(file_path, "wb") as f:
            content = await file.read()
            f.write(content)

        # Read and validate the Excel file
        df = pd.read_excel(file_path)

        return {
            "message": "File uploaded successfully",
            "filename": file.filename,
            "rows": len(df),
            "columns": len(df.columns),
            "column_names": df.columns.tolist()
        }
    except Exception as e:
        raise HTTPException(status_code=400, detail=f"Failed to upload file: {str(e)}")


@app.get("/dataset-info", tags=["Data"])
async def get_dataset_info():
    """Get information about the current dataset"""
    try:
        data_path = Path("data/housing.xlsx")
        if not data_path.exists():
            return {
                "status": "no_dataset",
                "message": "No dataset found. Please upload a dataset first."
            }

        df = pd.read_excel(data_path)

        return {
            "status": "dataset_available",
            "rows": len(df),
            "columns": len(df.columns),
            "column_names": df.columns.tolist(),
            "data_types": df.dtypes.astype(str).to_dict(),
            "null_counts": df.isnull().sum().to_dict(),
            "file_path": str(data_path)
        }
    except Exception as e:
        raise HTTPException(status_code=400, detail=f"Error reading dataset: {str(e)}")