"use client";
import React, { useState, useRef, useEffect } from 'react';
import { Grid, TextField, Paper, Typography, List, ListItem, ListItemText } from '@mui/material';
import { handleSearch } from '@/app/utils/handleSearch';
import { fetchSearchResults } from '@/app/utils/fetchSearchResults';

const ItemWithDropdown = ({
    zid,
    handleChange,
    touched,
    errors,
    setFieldValue,
    values,
    supConfig,
}) => {
    const [supDropdownOpen, setSupDropdownOpen] = useState(false);
    const [searchResults, setSearchResults] = useState([]);
    const [dropdownPosition, setDropdownPosition] = useState(null);
    const itemRef = useRef(null);
    const dropdownRef = useRef(null);
    const handleSearch = async (query) => {

        const apiSupUrl = `api/products/${zid}/search?searchText=${query}&searchFields=xitem,xdesc`;
        console.log(apiSupUrl)
        try {
            const results = await fetchSearchResults(query, apiSupUrl, supConfig);
            setSearchResults(results);
            setSupDropdownOpen(true);
        } catch (error) {
            console.error("Error in search:", error);
            setSupDropdownOpen(false);
        }
    };

    const handleInputChange = (e) => {
        handleChange(e);
        const query = e.target.value;

        // console.log(query)
        const rect = itemRef.current.getBoundingClientRect();
        setDropdownPosition(rect);
        console.log(rect)
        if (query.trim() === '') {
            setSupDropdownOpen(false);
        } else {
            handleSearch(query);
        }
    };

    useEffect(() => {
        const handleOutsideClick = (event) => {
            // console.log("clicked")
            if (dropdownRef.current && !dropdownRef.current.contains(event.target) && !itemRef.current.contains(event.target)) {
                setSupDropdownOpen(false); 
            }
        };

        document.addEventListener('mousedown', handleOutsideClick);
        return () => document.removeEventListener('mousedown', handleOutsideClick);
    }, []);



    return (
        <>
            {/* Dropdown Component */}
            {supDropdownOpen && (
                <Paper
                ref={dropdownRef}
                    elevation={4}
                    sx={{
                        position: 'absolute',
                        top: dropdownPosition ? dropdownPosition.bottom-60 : 0,
                         left: dropdownPosition ? dropdownPosition.left-360 : 0,
                        width: dropdownPosition ? dropdownPosition.width : 'auto',
                        maxHeight: 400,
                        overflowY: 'auto',
                        zIndex: 1300,
                        borderRadius: 2,
                    }}
                >
                    {/* Dropdown Content */}
                    <List dense>
                        {searchResults.map((item, index) => (
                            <ListItem
                                button
                                key={index}
                                onClick={() => {
                                    setFieldValue('heading.xitem', item.xitem); // Set Supplier ID
                                    setFieldValue('heading.xdesc', item.xdesc); // Optionally set Supplier Name
                                    setSupDropdownOpen(false); // Close dropdown after selection
                                }}
                                sx={{
                                    bgcolor: index % 2 === 0 ? 'white' : 'grey.100',
                                    '&:hover': {
                                        backgroundColor: 'grey.300',
                                    },
                                }}
                            >
                                <ListItemText primary={item.xdesc} secondary={item.xitem} />
                            </ListItem>
                        ))}
                    </List>
                </Paper>
            )}

            {/* TextField for Supplier ID */}
            <Grid item xs={6}>
                <TextField
                    ref={itemRef}
                    label="Item Code"
                    name="heading.xitem"
                    value={values.heading.xitem}
                    fullWidth
                    size="small"
                    onChange={handleInputChange}
                    error={touched.heading?.xitem && Boolean(errors.heading?.xitem)}
                    helperText={touched.heading?.xitem && errors.heading?.xitem}
                />
            </Grid>
        </>
    );
};

export default ItemWithDropdown;
