import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { Provider } from 'react-redux';
import { store } from './store';
import Signin from './components/Signin';
import Signup from './components/Signup';
import Profile from './components/Profile';
import AuthDemo from './components/AuthDemo';
import { useSelector } from 'react-redux';
import { RootState } from './store';

const ProtectedRoute: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const token = useSelector((state: RootState) => state.auth.token);
  return token ? <>{children}</> : <Navigate to="/signin" />;
};

const App: React.FC = () => {
  return (
    <Provider store={store}>
      <Router>
        <div style={{ fontFamily: 'Arial, sans-serif' }}>
          <Routes>
            <Route path="/signin" element={<Signin />} />
            <Route path="/signup" element={<Signup />} />
            <Route 
              path="/profile" 
              element={
                <ProtectedRoute>
                  <Profile />
                </ProtectedRoute>
              } 
            />
            <Route path="/demo" element={<AuthDemo />} />
            <Route path="/" element={<Navigate to="/profile" />} />
          </Routes>
        </div>
      </Router>
    </Provider>
  );
};

export default App;