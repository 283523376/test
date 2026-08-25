from pydantic import BaseModel, Field, validator
from typing import List, Union, Optional, Dict, Any
from datetime import datetime


class PredictionRequest(BaseModel):
    """Request schema for prediction"""
    features: Union[List[float], List[List[float]]] = Field(
        ...,
        description="Single feature vector or list of feature vectors"
    )

    @validator('features')
    def validate_features(cls, v):
        if isinstance(v, list) and len(v) > 0:
            if isinstance(v[0], list):
                # Batch validation
                for features in v:
                    if not features:
                        raise ValueError("Feature vector cannot be empty")
                return v
            else:
                # Single validation
                if not v:
                    raise ValueError("Feature vector cannot be empty")
                return v
        return v

    class Config:
        json_schema_extra = {
            "example": {
                "features": [0.00632, 18.0, 2.31, 0, 0.538, 6.575,
                             65.2, 4.09, 1, 296, 15.3, 396.9, 4.98]
            }
        }


class PredictionResponse(BaseModel):
    """Response schema for single prediction"""
    prediction: float = Field(..., description="Predicted housing price")
    features: List[float] = Field(..., description="Input features used for prediction")
    timestamp: datetime = Field(default_factory=datetime.now)

    class Config:
        json_schema_extra = {
            "example": {
                "prediction": 24.5,
                "features": [0.00632, 18.0, 2.31, 0, 0.538, 6.575, 65.2, 4.09, 1, 296, 15.3, 396.9, 4.98],
                "timestamp": "2026-08-20T10:00:00"
            }
        }


class BatchPredictionRequest(BaseModel):
    """Request schema for batch prediction"""
    features: List[List[float]] = Field(
        ...,
        description="List of feature vectors for batch prediction"
    )


class BatchPredictionResponse(BaseModel):
    """Response schema for batch prediction"""
    predictions: List[float] = Field(..., description="List of predicted prices")
    count: int = Field(..., description="Number of predictions")
    timestamp: datetime = Field(default_factory=datetime.now)


class ModelInfoResponse(BaseModel):
    """Response schema for model information"""
    coefficients: List[float] = Field(..., description="Model coefficients")
    intercept: float = Field(..., description="Model intercept")
    r2_score: float = Field(..., description="R-squared score")
    mse: float = Field(..., description="Mean squared error")
    mae: float = Field(..., description="Mean absolute error")
    feature_names: List[str] = Field(..., description="Feature names")
    is_trained: bool = Field(..., description="Whether the model is trained")
    model_type: str = Field(..., description="Type of model used")
    target_column: str = Field(..., description="Target column name")
    training_samples: int = Field(..., description="Number of training samples")


class HealthResponse(BaseModel):
    """Response schema for health check"""
    status: str = Field(..., description="Health status")
    model_loaded: bool = Field(..., description="Whether the model is loaded")
    model_trained: bool = Field(..., description="Whether the model is trained")
    feature_count: int = Field(..., description="Number of features")
    timestamp: datetime = Field(default_factory=datetime.now)


class TrainResponse(BaseModel):
    """Response schema for model training"""
    message: str = Field(..., description="Training status message")
    metrics: Dict[str, Any] = Field(..., description="Training metrics")
    feature_count: int = Field(..., description="Number of features")
    training_samples: int = Field(..., description="Number of training samples")
    test_samples: int = Field(..., description="Number of test samples")


class FeatureImportanceItem(BaseModel):
    """Feature importance item"""
    feature: str = Field(..., description="Feature name")
    coefficient: float = Field(..., description="Model coefficient")
    absolute_importance: float = Field(..., description="Absolute coefficient value")


class FeatureImportanceResponse(BaseModel):
    """Response schema for feature importance"""
    features: List[FeatureImportanceItem] = Field(..., description="Feature importance list")
    total_features: int = Field(..., description="Total number of features")