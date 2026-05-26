const Input = ({
  label,
  type,
  name,
  value,
  onChange,
  placeholder,
  error,
}) => {
  return (
    <div className="input-group">

      <label>{label}</label>

      <input
        type={type}
        name={name}
        value={value}
        onChange={onChange}
        placeholder={placeholder}
      />

      {error && (
        <p className="error-text">
          {error}
        </p>
      )}

    </div>
  );
};

export default Input;