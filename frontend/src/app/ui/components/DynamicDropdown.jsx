import React, { useState, useEffect, useRef } from 'react';
import { Box, Paper, Typography, List, ListItem, ListItemText, Popper } from '@mui/material';

const DynamicDropdown = ({
    isOpen,
    onClose,
    triggerRef,
    data = [],
    headers = [],
    onSelect,
    rect,
    dropdownWidth, // Optional: dynamically calculated if not provided
    dropdownHeight = 400,
}) => {
    const dropdownRef = useRef(null);
    const [position, setPosition] = useState({ top: 0, left: 0, width: 0 });
    const [hoveredIndex, setHoveredIndex] = useState(null);

    useEffect(() => {
        if (isOpen && triggerRef?.current) {
            const triggerRect = triggerRef.current.getBoundingClientRect();
            const modalContainer = document.querySelector('.MuiModal-root');
            const modalRect = modalContainer?.getBoundingClientRect();

            if (rect) {
                setPosition({
                    top: rect.top ,
                    left: rect.left,
                });
            } else {
                setPosition({
                    top: modalRect ? triggerRect.bottom - modalRect.top : window.scrollY + triggerRect.bottom,
                    left: modalRect ? triggerRect.left - modalRect.left : window.scrollX + triggerRect.left,
                    width: dropdownWidth || triggerRect.width, // Use dynamic width if not provided
                });
            }
        }
    }, [isOpen, triggerRef, dropdownWidth, rect]);

    useEffect(() => {
        const handleOutsideClick = (event) => {
            if (dropdownRef.current && !dropdownRef.current.contains(event.target)) {
                onClose();
            }
        };

        if (isOpen) {
            document.addEventListener('mousedown', handleOutsideClick);
        }
        return () => document.removeEventListener('mousedown', handleOutsideClick);
    }, [isOpen, onClose]);

    if (!isOpen) return null;

    return (
        <Popper
            open={isOpen}
            anchorEl={triggerRef.current} // Position relative to the trigger element
            placement="bottom-start" // Positions it below the search field
            modifiers={[
                {
                    name: 'preventOverflow',
                    options: {
                        boundary: 'window', // Ensures dropdown does not overflow the window
                    },
                },
                {
                    name: 'offset',
                    options: {
                        offset: [0, 8], // Optional: Adds space between the input and dropdown
                    },
                },
            ]}
            disableInteractive
        >
        <Paper
            ref={dropdownRef}
            elevation={4}
            sx={{
                position: 'absolute',
                top: position.top,
                left: position.left,
                width: position.width,
                maxHeight: dropdownHeight,
                overflowY: 'auto',
                zIndex: 1900,
                borderRadius: 2,
            }}
        >
            {/* Header Row */}
            <Box
                sx={{
                    display: 'flex',
                    p: 1,
                    bgcolor: 'grey.200',
                    borderBottom: 1,
                    borderColor: 'divider',
                    fontWeight: 'bold',
                }}
            >
                {headers.map((header, index) => (
                    <Typography
                        key={index}
                        variant="subtitle2"
                        sx={{ flex: 1, textAlign: 'left', pr: 1 }}
                    >
                        {header}
                    </Typography>
                ))}
            </Box>
            <List dense disablePadding>
                {data.map((item, index) => (
                    <ListItem
                        key={index}
                        button
                        onClick={() => onSelect(item)}
                        onMouseEnter={() => setHoveredIndex(index)}
                        onMouseLeave={() => setHoveredIndex(null)}
                        sx={{
                            display: 'flex',
                            bgcolor: hoveredIndex === index ? 'grey.300' : index % 2 === 0 ? 'white' : 'grey.50',
                            transition: 'background-color 0.3s ease',
                            px: 1,
                            py: 0.5,
                        }}
                    >
                        {Object.values(item).map((value, idx) => (
                            <ListItemText
                                key={idx}
                                primary={value}
                                primaryTypographyProps={{
                                    variant: 'body2',
                                    sx: { flex: 1, textAlign: 'left', pr: 1 },
                                }}
                            />
                        ))}
                    </ListItem>
                ))}
            </List>
        </Paper>
        </Popper>
    );
};

export default DynamicDropdown;
