// A small spinner with a message
function Loading({ text }) {
  return (
    <div className="loading">
      <div className="spinner" />
      <span>{text || 'Loading...'}</span>
    </div>
  );
}

export default Loading;
