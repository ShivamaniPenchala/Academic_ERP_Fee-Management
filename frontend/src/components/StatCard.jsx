// A dashboard card: title on top, big value, optional small note
function StatCard({ title, value, note, color }) {
  return (
    <div className={'stat-card ' + (color ? 'stat-' + color : '')}>
      <div className="stat-title">{title}</div>
      <div className="stat-value">{value}</div>
      {note && <div className="stat-note">{note}</div>}
    </div>
  );
}

export default StatCard;
