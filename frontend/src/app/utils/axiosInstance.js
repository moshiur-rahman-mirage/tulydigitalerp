import axios from "axios";

// Fallback base URL in case the config is not loaded or fails to load.
const defaultBaseUrl = "http://localhost:8080/";
// const defaultBaseUrl = "http://172.20.20.96:8080/";

// Create the Axios instance immediately with the default base URL.
const axiosInstance = axios.create({
  baseURL: defaultBaseUrl,
});

const configPromise = axios
  .get("/api/config")
  .then((response) => {
    const finalUrl = response.data.apiBaseUrl || defaultBaseUrl;
    axiosInstance.defaults.baseURL = finalUrl;
    return finalUrl;
  })
  .catch((error) => {
    console.error("Failed to load config, using default base URL:", error);
    return defaultBaseUrl;
  });

axiosInstance.interceptors.request.use(
  async (config) => {
    await configPromise; // Ensure that the config (and baseURL update) has completed.
    const token = localStorage.getItem("token");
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

axiosInstance.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response && error.response.status === 401) {
      // Handle unauthorized cases (e.g., redirect to login, show a message, etc.)
      // For example:
      // window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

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
      headers: {
        "Content-Type": "application/json",
        ...headers,
      },
    });
    return response.data;
  } catch (error) {
    console.error("PUT Request failed:", error);
    throw error;
  }
};

// Standardized method for DELETE requests.
axiosInstance.deleteByUrl = async (url) => {
  try {
    const response = await axiosInstance.delete(url);
    return response.data;
  } catch (error) {
    console.error("DELETE Request failed:", error);
    throw error;
  }
};

// Export the Axios instance synchronously. Any file importing this instance will get the same one.
export default axiosInstance;
