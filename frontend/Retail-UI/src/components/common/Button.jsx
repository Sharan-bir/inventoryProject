const Button = ({ text, loading }) => {
  return (
    <button className="btn" disabled={loading}>
      {loading ? "Please wait..." : text}
    </button>
  );
};

export default Button;