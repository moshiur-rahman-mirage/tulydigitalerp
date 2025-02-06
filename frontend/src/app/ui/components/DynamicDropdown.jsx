import React, { useState, useEffect, useRef, useCallback, memo } from 'react';
import { Box, Paper, Typography, ListItem, ListItemText } from '@mui/material';
import { FixedSizeList } from 'react-window';

const HEADER_HEIGHT = 40;
const ROW_HEIGHT = 36;

// Static styles
const paperStyles = {
  position: 'absolute',
  zIndex: 1900,
  borderRadius: 2,
  overflow: 'hidden',
  display: 'flex',
  flexDirection: 'column'
};

const headerStyles = {
  display: 'flex',
  p: 1,
  bgcolor: 'grey.200',
  borderBottom: 1,
  borderColor: 'divider',
  height: HEADER_HEIGHT,
  flexShrink: 0
};

const listItemStyles = {
  display: 'flex',
  alignItems: 'center',
  px: 1,
  '&:hover': { bgcolor: 'grey.300' },
  transition: 'background-color 0.3s ease'
};

const textStyles = {
  variant: 'body2',
  sx: { flex: 1, textAlign: 'left', fontSize: '13px', pr: 1 }
};

const Row = memo(({ index, style, data }) => {
  const { items, onSelect } = data;
  const item = items[index];

  return (
    <ListItem
      button
      onClick={() => onSelect(item)}
      style={style}
      sx={{
        ...listItemStyles,
        bgcolor: index % 2 === 0 ? 'white' : 'grey.50'
      }}
    >
      {Object.values(item).map((value, idx) => (
        <ListItemText
          key={idx}
          primary={value}
          primaryTypographyProps={textStyles}
        />
      ))}
    </ListItem>
  );
});

const DynamicDropdown = ({
  isOpen,
  onClose,
  dropdownPosition = { top: 0, left: 0, width: 400 },
  data = [],
  headers = [],
  onSelect,
  dropdownHeight = 400,
}) => {
  const dropdownRef = useRef(null);

  useEffect(() => {
    const handleOutsideClick = (event) => {
      if (dropdownRef.current && !dropdownRef.current.contains(event.target)) {
        onClose();
      }
    };

    if (isOpen) document.addEventListener('mousedown', handleOutsideClick);
    return () => document.removeEventListener('mousedown', handleOutsideClick);
  }, [isOpen, onClose]);

  const listHeight = dropdownHeight - (headers.length ? HEADER_HEIGHT : 0);
  const { top, left, width } = dropdownPosition;

  if (!isOpen) return null;

  return (
    <Paper
      ref={dropdownRef}
      elevation={4}
      sx={{
        ...paperStyles,
        top: `${top}px`,
        left: `${left}px`,
        width: `${width}px`,
        height: `${dropdownHeight}px`
      }}
    >
      {/* Header Row */}
      {headers.length > 0 && (
        <Box sx={headerStyles}>
          {headers.map((header, index) => (
            <Typography key={index} {...textStyles}>
              {header}
            </Typography>
          ))}
        </Box>
      )}

      <FixedSizeList
        height={listHeight}
        width={width}
        itemCount={data.length}
        itemSize={ROW_HEIGHT}
        itemData={{ items: data, onSelect }}
      >
        {Row}
      </FixedSizeList>
    </Paper>
  );
};

export default memo(DynamicDropdown);