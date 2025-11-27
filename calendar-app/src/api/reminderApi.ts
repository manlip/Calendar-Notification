import api from './axios';
import { ApiResponse, Reminder, ReminderRequest } from '../types';

/**
 * Fetch reminders within one year from the specified date
 * @param date - Base date for filtering (optional, defaults to today)
 * @param sort - Sort options: date, time, id (comma-separated)
 */
export const getReminders = async (
  date?: string,
  sort?: string
): Promise<ApiResponse<Reminder[]>> => {
  const params = new URLSearchParams();
  if (date) params.append('date', date);
  if (sort) params.append('sort', sort);
  
  const query = params.toString();
  const url = `/reminders${query ? `?${query}` : ''}`;
  
  const response = await api.get<ApiResponse<Reminder[]>>(url);
  return response.data;
};

/**
 * Create a new reminder
 */
export const createReminder = async (
  reminder: ReminderRequest
): Promise<ApiResponse<Reminder>> => {
  const response = await api.post<ApiResponse<Reminder>>('/reminders', reminder);
  return response.data;
};

/**
 * Update an existing reminder
 */
export const updateReminder = async (
  id: number,
  reminder: ReminderRequest
): Promise<ApiResponse<Reminder>> => {
  const response = await api.put<ApiResponse<Reminder>>(`/reminders/${id}`, reminder);
  return response.data;
};

/**
 * Delete a reminder by ID
 */
export const deleteReminder = async (
  id: number
): Promise<ApiResponse<void>> => {
  const response = await api.delete<ApiResponse<void>>(`/reminders/${id}`);
  return response.data;
};

