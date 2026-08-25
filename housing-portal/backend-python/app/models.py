import numpy as np
import pandas as pd
from sklearn.linear_model import LinearRegression, Ridge, Lasso
from sklearn.preprocessing import StandardScaler, LabelEncoder
from sklearn.model_selection import train_test_split
from sklearn.metrics import mean_squared_error, r2_score, mean_absolute_error
from sklearn.impute import SimpleImputer
import joblib
import os
from pathlib import Path
from typing import List, Dict, Any, Optional, Tuple
import warnings

warnings.filterwarnings('ignore')


class HousingPriceModel:
    """Housing price prediction model wrapper with Excel support"""

    def __init__(self, model_type: str = 'linear'):
        """
        Initialize the model

        Args:
            model_type: 'linear', 'ridge', or 'lasso'
        """
        self.model = None
        self.scaler = None
        self.imputer = None
        self.encoders = {}  # For categorical variables
        self.feature_names = None
        self.categorical_features = []
        self.numerical_features = []
        self.metrics = {}
        self.is_trained = False
        self.model_type = model_type
        self.target_column = None

    def preprocess_data(self, X: pd.DataFrame) -> np.ndarray:
        """
        Preprocess the data: handle missing values, encode categoricals, scale

        Args:
            X: Features DataFrame

        Returns:
            Preprocessed numpy array
        """
        if self.imputer is None:
            self.imputer = SimpleImputer(strategy='median')

        # Separate categorical and numerical features
        self.categorical_features = X.select_dtypes(include=['object', 'category']).columns.tolist()
        self.numerical_features = X.select_dtypes(include=[np.number]).columns.tolist()

        # Handle categorical features
        X_processed = X.copy()
        for cat_col in self.categorical_features:
            if cat_col not in self.encoders:
                self.encoders[cat_col] = LabelEncoder()
                # Fit on all unique values
                all_values = X[cat_col].astype(str).unique()
                self.encoders[cat_col].fit(all_values)
            # Transform
            X_processed[cat_col] = X_processed[cat_col].astype(str)
            X_processed[cat_col] = self.encoders[cat_col].transform(X_processed[cat_col])

        # Convert to numeric
        X_numeric = X_processed[self.numerical_features + self.categorical_features].astype(float)

        # Handle missing values
        if self.imputer:
            X_imputed = self.imputer.transform(X_numeric)
        else:
            X_imputed = X_numeric.values

        # Scale features
        if self.scaler:
            X_scaled = self.scaler.transform(X_imputed)
        else:
            X_scaled = X_imputed

        return X_scaled

    def train(self, data_path: str = "data/housing.xlsx",
              target_column: Optional[str] = None,
              test_size: float = 0.2,
              random_state: int = 42) -> Dict[str, Any]:
        """
        Train the model on Excel data

        Args:
            data_path: Path to Excel file
            target_column: Name of target column (auto-detected if None)
            test_size: Test set proportion
            random_state: Random seed

        Returns:
            Dictionary with training metrics
        """
        try:
            # Load Excel data
            df = pd.read_excel(data_path)

            # Auto-detect target column if not provided
            if target_column is None:
                # Look for common target column names
                common_targets = ['price', 'MEDV', 'target', 'SalePrice', 'value', 'Price']
                for col in common_targets:
                    if col in df.columns:
                        target_column = col
                        break

                if target_column is None:
                    # Use the last column as target
                    target_column = df.columns[-1]

            self.target_column = target_column

            # Separate features and target
            X = df.drop(columns=[target_column])
            y = df[target_column]

            # Store feature names
            self.feature_names = X.columns.tolist()

            # Train-test split
            X_train, X_test, y_train, y_test = train_test_split(
                X, y, test_size=test_size, random_state=random_state
            )

            # Create imputer and scaler
            self.imputer = SimpleImputer(strategy='median')

            # Handle categorical features in training
            X_train_processed = self.preprocess_data(X_train)

            # Scale features
            self.scaler = StandardScaler()
            X_train_scaled = self.scaler.fit_transform(X_train_processed)

            # Choose model
            if self.model_type == 'ridge':
                self.model = Ridge(alpha=1.0, random_state=random_state)
            elif self.model_type == 'lasso':
                self.model = Lasso(alpha=1.0, random_state=random_state)
            else:
                self.model = LinearRegression()

            # Train model
            self.model.fit(X_train_scaled, y_train)

            # Transform test data
            X_test_processed = self.preprocess_data(X_test)
            X_test_scaled = self.scaler.transform(X_test_processed)

            # Calculate metrics
            y_pred_train = self.model.predict(X_train_scaled)
            y_pred_test = self.model.predict(X_test_scaled)

            # Store metrics
            self.metrics = {
                'r2_score_train': r2_score(y_train, y_pred_train),
                'r2_score_test': r2_score(y_test, y_pred_test),
                'mse_train': mean_squared_error(y_train, y_pred_train),
                'mse_test': mean_squared_error(y_test, y_pred_test),
                'mae_train': mean_absolute_error(y_train, y_pred_train),
                'mae_test': mean_absolute_error(y_test, y_pred_test),
                'coefficients': self.model.coef_.tolist(),
                'intercept': float(self.model.intercept_),
                'training_samples': len(y_train),
                'test_samples': len(y_test),
                'model_type': self.model_type,
                'target_column': self.target_column
            }

            self.is_trained = True
            return self.metrics

        except Exception as e:
            raise Exception(f"Error training model: {str(e)}")

    def train_dummy(self):
        """Create a dummy model for demonstration"""
        # Create dummy feature names (12 common housing features)
        self.feature_names = [
            'CRIM', 'ZN', 'INDUS', 'CHAS', 'NOX', 'RM',
            'AGE', 'DIS', 'RAD', 'TAX', 'PTRATIO', 'B', 'LSTAT'
        ]

        self.target_column = 'MEDV'
        self.categorical_features = ['CHAS']
        self.numerical_features = [f for f in self.feature_names if f != 'CHAS']

        # Create dummy model with random coefficients
        np.random.seed(42)
        n_features = len(self.feature_names)

        # Create dummy coefficients (range: -10 to 10)
        coefs = np.random.uniform(-10, 10, n_features)
        intercept = 20.0

        # Create a simple linear model
        class DummyModel:
            def __init__(self, coefs, intercept):
                self.coef_ = coefs
                self.intercept_ = intercept

            def predict(self, X):
                return X @ self.coef_ + self.intercept_

        self.model = DummyModel(coefs, intercept)
        self.scaler = StandardScaler()

        # Dummy metrics
        self.metrics = {
            'r2_score_train': 0.85,
            'r2_score_test': 0.80,
            'mse_train': 15.2,
            'mse_test': 18.7,
            'mae_train': 2.8,
            'mae_test': 3.2,
            'coefficients': coefs.tolist(),
            'intercept': intercept,
            'training_samples': 400,
            'test_samples': 100,
            'model_type': 'dummy',
            'target_column': 'MEDV'
        }

        self.is_trained = True

    def predict(self, features: List[float]) -> float:
        """Predict single sample"""
        if not self.is_trained:
            raise ValueError("Model is not trained yet")

        # Convert to numpy array and reshape
        X = np.array(features).reshape(1, -1)

        # Scale features
        if self.scaler:
            X_scaled = self.scaler.transform(X)
        else:
            X_scaled = X

        # Predict
        prediction = self.model.predict(X_scaled)
        return float(prediction[0])

    def predict_batch(self, features_list: List[List[float]]) -> np.ndarray:
        """Predict multiple samples"""
        if not self.is_trained:
            raise ValueError("Model is not trained yet")

        # Convert to numpy array
        X = np.array(features_list)

        # Scale features
        if self.scaler:
            X_scaled = self.scaler.transform(X)
        else:
            X_scaled = X

        # Predict
        predictions = self.model.predict(X_scaled)
        return predictions

    def get_model_info(self) -> Dict[str, Any]:
        """Get model information"""
        if not self.is_trained:
            raise ValueError("Model is not trained yet")

        return {
            'coefficients': self.metrics['coefficients'],
            'intercept': self.metrics['intercept'],
            'r2_score': self.metrics['r2_score_test'],
            'mse': self.metrics['mse_test'],
            'mae': self.metrics['mae_test'],
            'feature_names': self.feature_names,
            'is_trained': self.is_trained,
            'model_type': self.metrics.get('model_type', 'linear'),
            'target_column': self.target_column,
            'training_samples': self.metrics.get('training_samples', 0)
        }

    def get_feature_names(self) -> List[str]:
        """Get feature names"""
        return self.feature_names if self.feature_names else []

    def save(self, path: str = "models/housing_model.joblib"):
        """Save the model"""
        os.makedirs(os.path.dirname(path), exist_ok=True)
        joblib.dump({
            'model': self.model,
            'scaler': self.scaler,
            'imputer': self.imputer,
            'encoders': self.encoders,
            'feature_names': self.feature_names,
            'categorical_features': self.categorical_features,
            'numerical_features': self.numerical_features,
            'metrics': self.metrics,
            'is_trained': self.is_trained,
            'model_type': self.model_type,
            'target_column': self.target_column
        }, path)

    def load(self, path: str = "models/housing_model.joblib"):
        """Load the model"""
        if not os.path.exists(path):
            raise FileNotFoundError(f"Model file not found: {path}")

        data = joblib.load(path)
        self.model = data['model']
        self.scaler = data['scaler']
        self.imputer = data.get('imputer')
        self.encoders = data.get('encoders', {})
        self.feature_names = data['feature_names']
        self.categorical_features = data.get('categorical_features', [])
        self.numerical_features = data.get('numerical_features', [])
        self.metrics = data['metrics']
        self.is_trained = data['is_trained']
        self.model_type = data.get('model_type', 'linear')
        self.target_column = data.get('target_column')