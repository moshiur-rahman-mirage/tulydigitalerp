import axios from "axios";

// Base URL from environment variable or fallback to localhost
const defaultBaseUrl = process.env.NEXT_PUBLIC_API_BASE_URL || "http://localhost:8080";

// Create the Axios instance immediately with the base URL
const axiosInstance = axios.create({
  baseURL: defaultBaseUrl,
});

// Request interceptor to add token if available
axiosInstance.interceptors.request.use(
  (config) => {
    const token = typeof window !== "undefined" ? localStorage.getItem("token") : null;
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    console.error("Request error:", error);
    return Promise.reject(error);
  }
);

// Response interceptor for handling common errors
axiosInstance.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response && error.response.status === 401) {
      // Optional: redirect to login or show unauthorized message
      // window.location.href = "/login";
    }
    return Promise.reject(error);
  }
);

// Helper methods
axiosInstance.getWithParams = async (url, params = {}) => {
  try {
    const response = await axiosInstance.get(url, { params });
    return response.data;
  } catch (error) {
    console.error("GET Request failed:", error);
    throw error;
  }
};

axiosInstance.postWithBody = async (url, body = {}) => {
  try {
    const response = await axiosInstance.post(url, body);
    return response.data;
  } catch (error) {
    console.error("POST Request failed:", error);
    throw error;
  }
};

axiosInstance.putWithBody = async (url, body = {}, headers = {}) => {
  try {
    const response = await axiosInstance.put(url, body, {
      headers: { "Content-Type": "application/json", ...headers },
    });
    return response.data;
  } catch (error) {
    console.error("PUT Request failed:", error);
    throw error;
  }
};

axiosInstance.deleteByUrl = async (url) => {
  try {
    const response = await axiosInstance.delete(url);
    return response.data;
  } catch (error) {
    console.error("DELETE Request failed:", error);
    throw error;
  }
};

export default axiosInstance;
