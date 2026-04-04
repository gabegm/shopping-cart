import axios from 'axios'

const api = axios.create({
  baseURL: '/api/v1',
  withCredentials: true, // send httpOnly JWT cookie automatically
  headers: { 'Content-Type': 'application/json' },
  // Axios reads the XSRF-TOKEN cookie (set by Spring's CookieCsrfTokenRepository)
  // and sends it back as X-XSRF-TOKEN on every mutating request automatically.
  xsrfCookieName: 'XSRF-TOKEN',
  xsrfHeaderName: 'X-XSRF-TOKEN',
})

api.interceptors.response.use(
  (res) => res,
  (error) => {
    if (error.response?.status === 401) {
      window.location.href = '/login'
    }
    return Promise.reject(error)
  },
)

export default api
