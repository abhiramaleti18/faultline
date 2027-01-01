export default function MetricCard({
  title,
  value,
  description,
  icon: Icon,
  tone = "neutral"
}) {
  return (
    <article className={`metric-card ${tone}`}>
      <div className="metric-top">
        <span>{title}</span>

        <div className="metric-icon">
          <Icon size={19} />
        </div>
      </div>

      <h3>{value}</h3>

      <p className="metric-description">
        {description}
      </p>
    </article>
  );
}