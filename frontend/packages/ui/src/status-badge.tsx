type Props = { ok: boolean; label: string };

export function StatusBadge({ ok, label }: Props) {
  return (
    <span
      role="status"
      style={{
        display: "inline-block",
        padding: "2px 10px",
        borderRadius: 999,
        fontSize: 14,
        background: ok ? "#e6f4ea" : "#fce8e6",
        color: ok ? "#137333" : "#a50e0e",
      }}
    >
      {label}
    </span>
  );
}
