import { convertBlobError } from './errors';

/**
 * Calls a download API (that returns a PDF blob) and makes the browser save it.
 * Example: await downloadPdf(() => downloadStudentReceipt(5001), 'Fee_Receipt_5001.pdf');
 */
export async function downloadPdf(requestFunction, fileName) {
  try {
    const response = await requestFunction();
    const blob = new Blob([response.data], { type: 'application/pdf' });
    const url = window.URL.createObjectURL(blob);

    // Create a hidden link, click it, then remove it
    const link = document.createElement('a');
    link.href = url;
    link.download = fileName;
    document.body.appendChild(link);
    link.click();
    link.remove();
    window.URL.revokeObjectURL(url);
  } catch (error) {
    await convertBlobError(error);
    throw error;
  }
}
