const Modal = ({
  title,
  children,
  onClose,
}) => {

  return (

    <div className="modal-overlay">

      <div className="modal-content">

        <div className="modal-header">

          <h2>{title}</h2>

          <button
            className="close-btn"
            onClick={onClose}
          >
            X
          </button>

        </div>

        {children}

      </div>

    </div>
  );
};

export default Modal;