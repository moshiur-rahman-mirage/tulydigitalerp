import React, { useEffect, useRef, memo } from 'react';
import PropTypes from 'prop-types';
import { Box, Paper, Typography, ListItem, ListItemText, ListItemButton } from '@mui/material';
import { FixedSizeList } from 'react-window';
import { styled } from '@mui/material/styles';

// Constants for header and row heights
const HEADER_HEIGHT = 40;
const ROW_HEIGHT = 36;

/**
 * Styled container for the dropdown.
 * Uses the theme's spacing, shape, and palette for consistency.
 */
const DropdownContainer = styled(Paper)(({ theme }) => ({
  position: 'absolute',
  zIndex: 1900,
  borderRadius: theme.shape.borderRadius,
  overflow: 'hidden',
  display: 'flex',
  flexDirection: 'column',
}));

/**
 * Styled header for the dropdown.
 * This is shown when headers are provided.
 */
const DropdownHeader = styled(Box)(({ theme }) => ({
  display: 'flex',
  padding: theme.spacing(1),
  backgroundColor: theme.palette.grey[200],
  borderBottom: `1px solid ${theme.palette.divider}`,
  height: HEADER_HEIGHT,
  flexShrink: 0,
}));


// const DropdownListItem = styled(ListItem)(({ theme, odd }) => ({
//   display: 'flex',
//   alignItems: 'center',
//   paddingLeft: theme.spacing(1),
//   paddingRight: theme.spacing(1),
//   transition: 'background-color 0.3s ease',
//   backgroundColor: odd ? theme.palette.grey[50] : theme.palette.common.white,
//   '&:hover': {
//     backgroundColor: theme.palette.grey[300],
//   },
// }));

const DropdownListItem = styled(ListItemButton, {
  shouldForwardProp: (prop) => prop !== 'odd', // don't forward `odd` to DOM
})(({ theme, odd }) => ({
  display: 'flex',
  alignItems: 'center',
  paddingLeft: theme.spacing(1),
  paddingRight: theme.spacing(1),
  transition: 'background-color 0.3s ease',
  backgroundColor: odd ? theme.palette.grey[50] : theme.palette.common.white,
  '&:hover': {
    backgroundColor: theme.palette.grey[300],
  },
}));


const StyledListItemText = styled(ListItemText)(({ theme }) => ({
  flex: 1,
  textAlign: 'left',
  fontSize: '13px',
  paddingRight: theme.spacing(1),
}));


const Row = memo(({ index, style, data }) => {
  const { items, onSelect } = data;
  const item = items[index];

  return (
    <DropdownListItem
      button
      onClick={() => onSelect(item)}
      style={style}
      odd={index % 2 !== 0}
    >
      {Object.values(item).map((value, idx) => (
        <StyledListItemText
          key={idx}
          primary={value}
          primaryTypographyProps={{ variant: 'body2' }}
        />
      ))}
    </DropdownListItem>
  );
});



const DynamicDropdown = ({
  isOpen,
  onClose,
  dropdownPosition = { top: 0, left: 0, width: 500 },
  data = [],
  headers = [],
  onSelect,
  dropdownHeight = 400,
  dropdownWidth=500
}) => {
  const dropdownRef = useRef(null);

  // Close the dropdown when clicking outside of it
  useEffect(() => {
    const handleOutsideClick = (event) => {
      if (dropdownRef.current && !dropdownRef.current.contains(event.target)) {
        onClose();
      }
    };

    if (isOpen) {
      document.addEventListener('mousedown', handleOutsideClick);
    }
    return () => {
      document.removeEventListener('mousedown', handleOutsideClick);
    };
  }, [isOpen, onClose]);

  // Calculate available list height (subtract header height if headers exist)
  const listHeight = dropdownHeight - (headers.length > 0 ? HEADER_HEIGHT : 0);
  const { top, left } = dropdownPosition;

  if (!isOpen) return null;

  return (
    <DropdownContainer
      ref={dropdownRef}
      elevation={4}
      sx={{
        top: `${top}px`,
        left: `${left}px`,
        width: `${dropdownWidth}px`,
        height: `${dropdownHeight}px`,
      }}
    >
      {/* Render header if headers are provided */}
      {headers.length > 0 && (
        <DropdownHeader>
          {headers.map((header, index) => (
            <Typography key={index} variant="body2" sx={{ flex: 1, textAlign: 'left', pr: 1 }}>
              {header}
            </Typography>
          ))}
        </DropdownHeader>
      )}

      {/* Render list of items using react-window for performance */}
      <FixedSizeList
        height={listHeight}
        width={dropdownWidth}
        itemCount={data.length}
        itemSize={ROW_HEIGHT}
        itemData={{ items: data, onSelect }}
      >
        {Row}
      </FixedSizeList>
    </DropdownContainer>
  );
};



// Export the component wrapped in React.memo to prevent unnecessary re-renders
export default memo(DynamicDropdown);
