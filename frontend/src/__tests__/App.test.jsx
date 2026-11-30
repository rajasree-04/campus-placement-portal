import { beforeEach, describe, expect, it, vi } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import App from '../App.jsx';

// The account panel is tested separately; these tests focus on the jobs page.
vi.mock('../AuthPanel.jsx', () => ({ default: () => <div>Mock account panel</div> }));

beforeEach(() => vi.stubGlobal('fetch', vi.fn()));

describe('App job listings', () => {
  it('shows a loading state, then backend jobs', async () => {
    let resolveFetch;
    fetch.mockImplementation(() => new Promise(resolve => { resolveFetch = resolve; }));
    render(<App />);
    expect(screen.getByRole('status')).toHaveTextContent('Loading jobs');
    resolveFetch({ok:true, json: async () => [{
      jobId: 17, companyName:'Demo Company', jobTitle:'Backend Engineer',
      minimumCgpa: 7, salaryLpa: 9, applicationDeadline:'2027-07-15', status:'OPEN'
    }]});
    expect(await screen.findByRole('heading', {name:'Backend Engineer'})).toBeInTheDocument();
    expect(screen.getByText('1 job found')).toBeInTheDocument();
  });

  it('shows an empty state when no jobs exist', async () => {
    fetch.mockResolvedValue({ok:true, json: async () => []});
    render(<App />);
    expect(await screen.findByText(/No jobs have been added yet/)).toBeInTheDocument();
  });

  it('shows an error when the backend returns HTTP 500', async () => {
    fetch.mockResolvedValue({ok:false,status:500});
    render(<App />);
    expect(await screen.findByRole('alert')).toHaveTextContent('HTTP 500');
  });

  it('refreshes the list when refresh is clicked', async () => {
    const user=userEvent.setup();
    fetch.mockResolvedValue({ok:true,json:async () => []});
    render(<App />);
    await screen.findByText(/No jobs have been added yet/);
    await user.click(screen.getByRole('button',{name:'Refresh jobs'}));
    await waitFor(() => expect(fetch).toHaveBeenCalledTimes(2));
  });

  it('filters jobs by title and company without additional requests', async () => {
    const user = userEvent.setup();
    fetch.mockResolvedValue({ok:true, json:async()=>[
      {jobId:1,companyName:'Alpha Tech',jobTitle:'Java Developer',minimumCgpa:7,salaryLpa:8,status:'OPEN'},
      {jobId:2,companyName:'Beta Labs',jobTitle:'Data Analyst',minimumCgpa:7,salaryLpa:9,status:'CLOSED'}
    ]});
    render(<App />);
    expect(await screen.findByRole('heading',{name:'Java Developer'})).toBeInTheDocument();
    await user.type(screen.getByRole('searchbox',{name:'Search jobs or companies'}),'beta');
    expect(screen.queryByRole('heading',{name:'Java Developer'})).not.toBeInTheDocument();
    expect(screen.getByRole('heading',{name:'Data Analyst'})).toBeInTheDocument();
    expect(screen.getByText('Showing 1 of 2 jobs')).toBeInTheDocument();
    expect(fetch).toHaveBeenCalledTimes(1);
  });

  it('filters by status and clears empty filter results', async () => {
    const user = userEvent.setup();
    fetch.mockResolvedValue({ok:true, json:async()=>[
      {jobId:3,companyName:'Alpha',jobTitle:'Open Role',minimumCgpa:6,salaryLpa:5,status:'OPEN'}
    ]});
    render(<App />);
    expect(await screen.findByRole('heading',{name:'Open Role'})).toBeInTheDocument();
    await user.selectOptions(screen.getByLabelText('Job status'),'CLOSED');
    expect(screen.getByText('No jobs match your filters.')).toBeInTheDocument();
    await user.click(screen.getByRole('button',{name:'Clear filters'}));
    expect(screen.getByRole('heading',{name:'Open Role'})).toBeInTheDocument();
  });

  it('offers an accessible retry after an API error', async () => {
    const user = userEvent.setup();
    fetch.mockResolvedValueOnce({ok:false,status:503})
      .mockResolvedValueOnce({ok:true,json:async()=>[]});
    render(<App />);
    expect(await screen.findByRole('alert')).toHaveTextContent('HTTP 503');
    await user.click(screen.getByRole('button',{name:'Try again'}));
    expect(await screen.findByText(/No jobs have been added yet/)).toBeInTheDocument();
    expect(fetch).toHaveBeenCalledTimes(2);
  });

});
