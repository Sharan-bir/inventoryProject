const ConfirmModal = ({ title, message, confirmLabel, cancelLabel, onConfirm, onCancel, type }) => {
  return (
    <div className="modal-overlay">
      <div className="confirm-modal">
        <div className={`confirm-icon ${type === "danger" ? "danger" : type === "success" ? "success" : ""}`}>
          {type === "danger" ? "⚠️" : type === "success" ? "✅" : "ℹ️"}
        </div>
        <h3 className="confirm-title">{title}</h3>
        <p className="confirm-message">{message}</p>
        <div className="confirm-actions">
          <button className="btn-cancel" onClick={onCancel}>{cancelLabel || "Cancel"}</button>
          <button className={`btn-confirm ${type === "danger" ? "danger" : ""}`} onClick={onConfirm}>
            {confirmLabel || "Confirm"}
          </button>
        </div>
      </div>
    </div>
  );
};

export default ConfirmModal;
