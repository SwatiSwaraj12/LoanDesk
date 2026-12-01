const rupees = new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' });
const percentages = new Intl.NumberFormat('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
const rates = new Intl.NumberFormat('en-IN', { maximumFractionDigits: 4 });
const dates = new Intl.DateTimeFormat('en-IN', { dateStyle: 'medium', timeStyle: 'short' });

export const money = (value) => rupees.format(value);
export const dti = (value) => percentages.format(value) + '%';
export const interestRate = (value) => rates.format(value) + '%';
export const dateTime = (value) => dates.format(new Date(value));
export const applicationId = (id) => '#' + id;

export const statuses = {
  AUTO_APPROVED: { label: 'Auto approved', tone: 'approved' },
  MANUAL_REVIEW: { label: 'Manual review', tone: 'review' },
  AUTO_REJECTED: { label: 'Auto rejected', tone: 'rejected' },
};
