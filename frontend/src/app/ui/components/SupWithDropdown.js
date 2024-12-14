"use client";
import React, { useState, useRef, useEffect } from 'react';
import { Grid, TextField, Paper, List, ListItem, ListItemText } from '@mui/material';
import { fetchSearchResults } from '@/app/utils/fetchSearchResults';

const SupWithDropdown = ({
    zid,
    handleChange,
    touched,
    errors,
    setFieldValue,
    values,  // formData
    supConfig,
}) => {
    const [supDropdownOpen, setSupDropdownOpen] = useState(false);
    const [searchResults, setSearchResults] = useState([]);
    const [dropdownPosition, setDropdownPosition] = useState(null);
    const supplierRef = useRef(null);
    const dropdownRef = useRef(null);

    const handleSearch = async (query) => {
        const apiSupUrl = `api/cacus/${zid}/search?searchText=${query}&searchFields=xcus,xorg,xmobile`;
        console.log(apiSupUrl);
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

        // console.log(query);
        const rect = supplierRef.current.getBoundingClientRect();
        setDropdownPosition(rect);
        // console.log(rect);
        if (query.trim() === '') {
            setSupDropdownOpen(false);
        } else {
            handleSearch(query);
        }
    };

    useEffect(() => {
        const handleOutsideClick = (event) => {
            if (dropdownRef.current && !dropdownRef.current.contains(event.target) && !supplierRef.current.contains(event.target)) {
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
                        top: dropdownPosition ? dropdownPosition.bottom - 60 : 0,
                        left: dropdownPosition ? dropdownPosition.left - 360 : 0,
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
                                    setFieldValue('xcus', item.xcus); // Set Supplier ID
                                    setFieldValue('xcusdesc', item.xorg); // Optionally set Supplier Name
                                    setSupDropdownOpen(false); // Close dropdown after selection
                                }}
                                sx={{
                                    bgcolor: index % 2 === 0 ? 'white' : 'grey.100',
                                    '&:hover': {
                                        backgroundColor: 'grey.300',
                                    },
                                }}
                            >
                                <ListItemText primary={item.xorg} secondary={item.xcus} />
                            </ListItem>
                        ))}
                    </List>
                </Paper>
            )}

            {/* TextField for Supplier ID */}
            <Grid item xs={6}>
                <TextField
                    ref={supplierRef}
                    label="Supplier ID"
                    name="xcus"
                    value={values.xcus}
                    fullWidth
                    size="small"
                    onChange={handleInputChange}
                    error={touched.xcus && Boolean(errors.xcus)}  // Updated to formData
                    helperText={touched.xcus && errors.xcus}  // Updated to formData
                />
            </Grid>
        </>
    );
};

export default SupWithDropdown;
