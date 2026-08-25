import joblib
import os
import pandas as pd
from pathlib import Path
from typing import Tuple, Dict, Any, Optional
from app.models import HousingPriceModel


def load_model(path: str = "models/housing_model.joblib") -> HousingPriceModel:
    """Load the model from disk"""
    model = HousingPriceModel()

    try:
        if os.path.exists(path):
            model.load(path)
            print(f"✅ Model loaded from {path}")
            return model
        else:
            print(f"⚠️ Model file not found at {path}")
            model.train_dummy()
            return model
    except Exception as e:
        print(f"⚠️ Error loading model: {e}")
        model.train_dummy()
        return model


def train_model_from_excel(
        data_path: str = "data/housing.xlsx",
        target_column: Optional[str] = None,
        test_size: float = 0.2,
        random_state: int = 42,
        model_type: str = 'linear'
) -> Tuple[HousingPriceModel, Dict[str, Any]]:
    """
    Train a model from Excel data

    Args:
        data_path: Path to Excel file
        target_column: Name of target column
        test_size: Test set proportion
        random_state: Random seed
        model_type: Type of model ('linear', 'ridge', 'lasso')

    Returns:
        Tuple of (trained model, metrics)
    """
    # Check if file exists
    if not os.path.exists(data_path):
        raise FileNotFoundError(f"Dataset not found: {data_path}")

    # Create model
    model = HousingPriceModel(model_type=model_type)

    # Train model
    metrics = model.train(
        data_path=data_path,
        target_column=target_column,
        test_size=test_size,
        random_state=random_state
    )

    return model, metrics


def get_data_summary(data_path: str = "data/housing.xlsx") -> Dict[str, Any]:
    """Get summary information about the Excel dataset"""
    if not os.path.exists(data_path):
        return {"error": "Dataset not found"}

    df = pd.read_excel(data_path)

    return {
        "rows": len(df),
        "columns": len(df.columns),
        "column_names": df.columns.tolist(),
        "data_types": df.dtypes.astype(str).to_dict(),
        "null_counts": df.isnull().sum().to_dict(),
        "numeric_columns": df.select_dtypes(include=['number']).columns.tolist(),
        "categorical_columns": df.select_dtypes(include=['object', 'category']).columns.tolist()
    }