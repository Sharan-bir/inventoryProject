const ProductDetails = ({ product }) => {
  return (
    <div className="details-container">
      <div className="detail-row">
        <span className="detail-label">Name</span>
        <span className="detail-value">{product.name}</span>
      </div>
      <div className="detail-row">
        <span className="detail-label">Category</span>
        <span className="detail-value"><span className="category-tag">{product.categoryName}</span></span>
      </div>
      <div className="detail-row">
        <span className="detail-label">Description</span>
        <span className="detail-value">{product.description || "-"}</span>
      </div>
      <div className="detail-row">
        <span className="detail-label">Price</span>
        <span className="detail-value price">₹{Number(product.price).toFixed(2)}</span>
      </div>
      <div className="detail-row">
        <span className="detail-label">Quantity</span>
        <span className="detail-value">
          <span className={`qty-badge ${product.quantity === 0 ? "out" : product.quantity < 10 ? "low" : ""}`}>
            {product.quantity}
          </span>
        </span>
      </div>
      <div className="detail-row">
        <span className="detail-label">Created</span>
        <span className="detail-value">{new Date(product.createdAt).toLocaleDateString()}</span>
      </div>
    </div>
  );
};

export default ProductDetails;
