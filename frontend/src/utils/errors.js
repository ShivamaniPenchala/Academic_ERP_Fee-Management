/**
 * Converts an Axios error into { message, status, fieldErrors } that pages can show.
 * The backend always sends errors as JSON: { status, message, fieldErrors }.
 */
export function getErrorInfo(error) {
  // No response at all: backend stopped, network problem or timeout
  if (!error || !error.response) {
    return {
      status: 0,
      message: 'Cannot reach the server. Please check that the backend is running on port 8080.',
      fieldErrors: {},
    };
  }

  const status = error.response.status;
  const data = error.response.data || {};

  if (status === 401) {
    return { status, message: 'Your session has expired or you are not logged in. Please log in again.', fieldErrors: {} };
  }
  if (data.message) {
    return { status, message: data.message, fieldErrors: data.fieldErrors || {} };
  }
  // The Vite proxy answers 500/502/504 without a JSON body when Spring Boot is not running
  if (status >= 500) {
    return { status, message: 'The server is not available right now. Please make sure the backend is running.', fieldErrors: {} };
  }
  return { status, message: 'Something went wrong. Please try again.', fieldErrors: {} };
}

/**
 * For file downloads the response type is "blob", so an error body is a Blob too.
 * This turns it back into JSON so getErrorInfo() can read the message.
 */
export async function convertBlobError(error) {
  if (error && error.response && error.response.data instanceof Blob) {
    try {
      const text = await error.response.data.text();
      error.response.data = JSON.parse(text);
    } catch (parseError) {
      error.response.data = {};
    }
  }
  return error;
}
