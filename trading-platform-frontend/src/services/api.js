import axios from 'axios';

const API_BASE_URL = "http://localhost:8080/api";

export const getPrices = () => axios.get(`${API_BASE_URL}/prices`);
export const getTradeHistory = () => axios.get(`${API_BASE_URL}/trades`);
export const placeOrder = (orderData) => axios.post(`${API_BASE_URL}/orders`, orderData);
export const getPositions = () => axios.get("http://localhost:8080/api/positions");