import axios from 'axios';

/**
 * One shared Axios instance for the whole app.
 *  - baseURL '/api'      : "/bills/due" becomes "/api/bills/due" (forwarded to Spring Boot by Vite)
 *  - withCredentials     : send the session cookie (JSESSIONID) so the backend knows who we are
 *  - xsrf settings       : Axios copies the XSRF-TOKEN cookie into the X-XSRF-TOKEN header
 *                          on POST requests (Spring Security CSRF protection)
 */
const axiosClient = axios.create({
  baseURL: '/api',
  withCredentials: true,
  xsrfCookieName: 'XSRF-TOKEN',
  xsrfHeaderName: 'X-XSRF-TOKEN',
  timeout: 15000,
});

export default axiosClient;
