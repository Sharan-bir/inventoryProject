import { useState, useRef, useEffect } from "react";

const SearchableSelect = ({ options, value, onChange, placeholder, labelKey, valueKey }) => {
  const [open, setOpen] = useState(false);
  const [search, setSearch] = useState("");
  const [highlightIdx, setHighlightIdx] = useState(-1);
  const ref = useRef(null);
  const inputRef = useRef(null);

  const selected = options.find((o) => o[valueKey] === value);

  const filtered = search
    ? options.filter((o) => String(o[labelKey]).toLowerCase().includes(search.toLowerCase()))
    : options;

  useEffect(() => {
    const handleClick = (e) => {
      if (ref.current && !ref.current.contains(e.target)) setOpen(false);
    };
    document.addEventListener("mousedown", handleClick);
    return () => document.removeEventListener("mousedown", handleClick);
  }, []);

  const handleSelect = (opt) => {
    onChange(opt[valueKey]);
    setOpen(false);
    setSearch("");
    setHighlightIdx(-1);
  };

  const handleKeyDown = (e) => {
    if (e.key === "ArrowDown") {
      e.preventDefault();
      setHighlightIdx((prev) => (prev < filtered.length - 1 ? prev + 1 : 0));
    } else if (e.key === "ArrowUp") {
      e.preventDefault();
      setHighlightIdx((prev) => (prev > 0 ? prev - 1 : filtered.length - 1));
    } else if (e.key === "Enter" && highlightIdx >= 0) {
      e.preventDefault();
      handleSelect(filtered[highlightIdx]);
    } else if (e.key === "Escape") {
      setOpen(false);
    }
  };

  return (
    <div className="searchable-select" ref={ref}>
      <div className="searchable-select-trigger" onClick={() => { setOpen(!open); inputRef.current?.focus(); }}>
        {selected ? (
          <span className="searchable-select-value">{selected[labelKey]}</span>
        ) : (
          <span className="searchable-select-placeholder">{placeholder}</span>
        )}
        <span className="select-arrow">▼</span>
      </div>
      {open && (
        <div className="searchable-select-dropdown">
          <input
            ref={inputRef}
            className="searchable-select-input"
            type="text"
            placeholder="Type to search..."
            value={search}
            onChange={(e) => { setSearch(e.target.value); setHighlightIdx(-1); }}
            onKeyDown={handleKeyDown}
            autoFocus
          />
          <div className="searchable-select-options">
            {filtered.length === 0 ? (
              <div className="searchable-select-no-results">No results found</div>
            ) : (
              filtered.map((opt, i) => (
                <div
                  key={opt[valueKey]}
                  className={`searchable-select-option ${highlightIdx === i ? "highlighted" : ""} ${opt[valueKey] === value ? "selected" : ""}`}
                  onClick={() => handleSelect(opt)}
                  onMouseEnter={() => setHighlightIdx(i)}
                >
                  {opt[labelKey]}
                </div>
              ))
            )}
          </div>
        </div>
      )}
    </div>
  );
};

export default SearchableSelect;
