import api from './axios';
import { ApiResponse, Holiday } from '../types';

/**
 * Fetch upcoming public holidays for the configured country
 */
export const getHolidays = async (): Promise<ApiResponse<Holiday[]>> => {
  const response = await api.get<ApiResponse<Holiday[]>>('/holidays');
  return response.data;
};

