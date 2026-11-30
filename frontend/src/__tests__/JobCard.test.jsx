import { describe, it, expect } from 'vitest';
import { render, screen, within } from '@testing-library/react';
import JobCard from '../JobCard.jsx';

const base = {
  jobId: 1, companyName: 'ABC Technologies', jobTitle: 'Software Engineer',
  minimumCgpa: 7.5, salaryLpa: 8, applicationDeadline: '2027-06-30', status: 'OPEN'
};

describe('JobCard', () => {
  it('shows a job returned by the backend', () => {
    render(<JobCard job={base} />);
    const card = screen.getByRole('article');
    expect(within(card).getByRole('heading', { name: 'Software Engineer' })).toBeInTheDocument();
    expect(within(card).getByText('ABC Technologies')).toBeInTheDocument();
    expect(within(card).getByText('8 LPA')).toBeInTheDocument();
    expect(within(card).getByText('OPEN')).toBeInTheDocument();
  });

  it('marks a closed job and handles missing salary', () => {
    render(<JobCard job={{...base, status:'CLOSED', salaryLpa:null}} />);
    expect(screen.getByText('CLOSED')).toHaveClass('status','closed');
    expect(screen.getByText('Not specified')).toBeInTheDocument();
  });
});
