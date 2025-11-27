// API Response wrapper
export interface ApiResponse<T> {
  timestamp: string;
  success: boolean;
  message: string;
  errorCode: string | null;
  data: T;
}

// Reminder types
export interface Reminder {
  id: number;
  date: string;      // yyyy-MM-dd
  time: string;      // HH:mm:ss
  note: string;
}

export interface ReminderRequest {
  date: string;      // yyyy-MM-dd
  time: string;      // HH:mm
  note: string;
}

// Holiday types
export interface Holiday {
  date: string;      // yyyy-MM-dd
  localName: string;
}

// Form types for Formik
export interface ReminderFormValues {
  date: string;
  time: string;
  note: string;
}

