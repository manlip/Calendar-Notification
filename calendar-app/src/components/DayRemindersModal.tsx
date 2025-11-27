import { Modal, Button } from 'react-bootstrap';
import { Reminder } from '../types';
import './DayRemindersModal.css';

interface DayRemindersModalProps {
  show: boolean;
  onClose: () => void;
  date: string;
  reminders: Reminder[];
  onDelete: (id: number) => Promise<void>;
  onEdit: (reminder: Reminder) => void;
  onAdd: () => void;
}

function DayRemindersModal({ 
  show, 
  onClose, 
  date, 
  reminders, 
  onDelete,
  onEdit,
  onAdd 
}: DayRemindersModalProps) {
  
  const formatDate = (dateStr: string): string => {
    const d = new Date(dateStr);
    return d.toLocaleDateString('en-US', { 
      weekday: 'long',
      year: 'numeric', 
      month: 'long', 
      day: 'numeric' 
    });
  };

  const formatTime = (time: string): string => {
    return time.substring(0, 5);
  };

  const handleDelete = async (id: number) => {
    try {
      await onDelete(id);
    } catch (error) {
      console.error('Failed to delete reminder:', error);
    }
  };

  const sortedReminders = [...reminders].sort((a, b) => a.time.localeCompare(b.time));

  return (
    <Modal show={show} onHide={onClose} centered className="day-reminders-modal">
      <Modal.Header closeButton>
        <Modal.Title>{formatDate(date)}</Modal.Title>
      </Modal.Header>
      <Modal.Body>
        {sortedReminders.length === 0 ? (
          <div className="no-reminders">
            <p className="text-muted mb-0">No reminders for this day</p>
          </div>
        ) : (
          <div className="reminders-list">
            {sortedReminders.map(reminder => (
              <div key={reminder.id} className="reminder-item">
                <button 
                  className="delete-btn"
                  onClick={() => handleDelete(reminder.id)}
                  title="Delete reminder"
                >
                  ✕
                </button>
                <div 
                  className="reminder-content"
                  onDoubleClick={() => onEdit(reminder)}
                  title="Double-click to edit"
                >
                  <span className="reminder-time">{formatTime(reminder.time)}</span>
                  <span className="reminder-note">{reminder.note}</span>
                </div>
              </div>
            ))}
          </div>
        )}
      </Modal.Body>
      <Modal.Footer>
        <Button variant="secondary" onClick={onClose}>
          Close
        </Button>
        <Button variant="primary" onClick={onAdd}>
          + Add Reminder
        </Button>
      </Modal.Footer>
    </Modal>
  );
}

export default DayRemindersModal;

