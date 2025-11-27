import { useEffect, useRef } from 'react';
import { Modal, Button, Form, Spinner } from 'react-bootstrap';
import { Formik, Field, ErrorMessage, FormikProps } from 'formik';
import * as Yup from 'yup';
import { Reminder, ReminderRequest } from '../types';
import './ReminderForm.css';

interface ReminderFormProps {
  show: boolean;
  onClose: () => void;
  onSave: (data: ReminderRequest) => Promise<void>;
  onDelete?: (id: number) => Promise<void>;
  reminder?: Reminder | null;
  selectedDate?: string;
}

interface FormValues {
  date: string;
  time: string;
  note: string;
}

function ReminderForm({ show, onClose, onSave, onDelete, reminder, selectedDate }: ReminderFormProps) {
  const formikRef = useRef<FormikProps<FormValues>>(null);

  // Calculate date constraints
  const today = new Date();
  today.setHours(0, 0, 0, 0);
  const minDate = today.toISOString().split('T')[0];
  
  const maxDateObj = new Date(today);
  maxDateObj.setFullYear(maxDateObj.getFullYear() + 1);
  const maxDate = maxDateObj.toISOString().split('T')[0];

  // Validation schema
  const validationSchema = Yup.object({
    date: Yup.date()
      .required('Date is required')
      .min(minDate, 'Date must be today or later')
      .max(maxDate, 'Date must be within one year'),
    time: Yup.string()
      .required('Time is required')
      .matches(/^([01]?[0-9]|2[0-3]):[0-5][0-9]$/, 'Invalid time format'),
    note: Yup.string()
      .required('Note is required')
      .min(1, 'Note cannot be empty')
      .max(1000, 'Note must be 1000 characters or less'),
  });

  // Initial values
  const getInitialValues = (): FormValues => {
    if (reminder) {
      return {
        date: reminder.date,
        time: reminder.time.substring(0, 5),
        note: reminder.note,
      };
    }
    return {
      date: selectedDate || minDate,
      time: '',
      note: '',
    };
  };

  // Reset form when modal opens/closes or reminder changes
  useEffect(() => {
    if (show && formikRef.current) {
      formikRef.current.resetForm({ values: getInitialValues() });
    }
  }, [show, reminder, selectedDate]);

  const handleSubmit = async (values: FormValues, { setSubmitting }: { setSubmitting: (isSubmitting: boolean) => void }) => {
    try {
      await onSave({
        date: values.date,
        time: values.time,
        note: values.note,
      });
      onClose();
    } catch (error) {
      console.error('Failed to save reminder:', error);
    } finally {
      setSubmitting(false);
    }
  };

  const handleDelete = async () => {
    if (reminder && onDelete) {
      try {
        await onDelete(reminder.id);
        onClose();
      } catch (error) {
        console.error('Failed to delete reminder:', error);
      }
    }
  };

  const isEditing = !!reminder;

  return (
    <Modal show={show} onHide={onClose} centered className="reminder-modal">
      <Modal.Header closeButton>
        <Modal.Title>{isEditing ? 'Edit Reminder' : 'New Reminder'}</Modal.Title>
      </Modal.Header>
      <Formik
        innerRef={formikRef}
        initialValues={getInitialValues()}
        validationSchema={validationSchema}
        onSubmit={handleSubmit}
        enableReinitialize
      >
        {({ handleSubmit, isSubmitting, isValid, dirty }) => (
          <Form noValidate onSubmit={handleSubmit}>
            <Modal.Body>
              <Form.Group className="mb-3">
                <Form.Label>Date <span className="text-danger">*</span></Form.Label>
                <Field
                  name="date"
                  type="date"
                  className="form-control"
                  min={minDate}
                  max={maxDate}
                />
                <ErrorMessage name="date" component="div" className="text-danger small mt-1" />
              </Form.Group>

              <Form.Group className="mb-3">
                <Form.Label>Time <span className="text-danger">*</span></Form.Label>
                <Field
                  name="time"
                  type="time"
                  className="form-control"
                />
                <ErrorMessage name="time" component="div" className="text-danger small mt-1" />
              </Form.Group>

              <Form.Group className="mb-3">
                <Form.Label>Note <span className="text-danger">*</span></Form.Label>
                <Field
                  name="note"
                  as="textarea"
                  rows={3}
                  className="form-control"
                  placeholder="Enter reminder note..."
                />
                <ErrorMessage name="note" component="div" className="text-danger small mt-1" />
              </Form.Group>
            </Modal.Body>
            <Modal.Footer>
              {isEditing && onDelete && (
                <Button variant="danger" onClick={handleDelete} className="me-auto">
                  Delete
                </Button>
              )}
              <Button variant="secondary" onClick={onClose}>
                Cancel
              </Button>
              <Button 
                variant="primary" 
                type="submit" 
                disabled={isSubmitting || (!isValid && dirty)}
              >
                {isSubmitting ? (
                  <>
                    <Spinner animation="border" size="sm" className="me-2" />
                    Saving...
                  </>
                ) : (
                  isEditing ? 'Update' : 'Create'
                )}
              </Button>
            </Modal.Footer>
          </Form>
        )}
      </Formik>
    </Modal>
  );
}

export default ReminderForm;

