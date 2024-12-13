import { useState } from "react";
import {
  Box,
  Button,
  Modal,
  TextField,
  Typography,
  IconButton,
  Grid,
} from "@mui/material";
import {
  Add as AddIcon,
  Delete as DeleteIcon,
  Close as CloseIcon,
} from "@mui/icons-material";
import { MdAddCircleOutline,MdDeleteForever  } from "react-icons/md";

export default function ProductReceiveForm({ onClose }) {
  const [formData, setFormData] = useState({
    heading: {
      receiveNo: "",
      supplierId: "",
      supplierName: "",
      store: "",
      date: "",
      challanNo: "",
    },
    products: [{ productId: "", quantity: 0, rate: 0 }],
  });

  const handleHeadingChange = (key, value) => {
    setFormData((prev) => {
      const updated = { ...prev.heading, [key]: value };
      if (key === "supplierId") {
        updated.supplierName = value ? `Supplier ${value}` : ""; // Simulating supplier name fetch
      }
      return { ...prev, heading: updated };
    });
  };

  const handleProductChange = (index, key, value) => {
    const updatedProducts = [...formData.products];
    updatedProducts[index][key] = value;
    setFormData((prev) => ({ ...prev, products: updatedProducts }));
  };

  const handleAddProduct = () => {
    setFormData((prev) => ({
      ...prev,
      products: [...prev.products, { productId: "", quantity: 0, rate: 0 }],
    }));
  };

  const handleRemoveProduct = (index) => {
    console.log("Index to remove:", index); // Debugging: Ensure correct index is passed
    console.log("Current products:", formData.products); // Debugging: Check current state
  
    const updatedProducts = formData.products.filter((_, i) => i !== index);
    console.log("Updated products:", updatedProducts); // Debugging: Verify filtering logic
  
    setFormData((prev) => ({ ...prev, products: updatedProducts }));
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    console.log("Form Data:", formData);
    // TODO: Implement form submission logic
  };

  return (
    <Modal open={true} onClose={onClose}>
      <Box
        sx={{
          position: "absolute",
          top: "50%",
          left: "50%",
          transform: "translate(-50%, -50%)",
          width: 800,
          bgcolor: "background.paper",
          boxShadow: 24,
          p: 4,
          borderRadius: 2,
        }}
      >
        <IconButton
          onClick={onClose}
          sx={{ position: "absolute", top: 8, right: 8 }}
        >
          <CloseIcon />
        </IconButton>
        <form onSubmit={handleSubmit}>
          {/* Heading Section */}
          <Typography variant="h6" mb={2}>
            Heading Section
          </Typography>
          <Grid container spacing={2} mb={4}>
            <Grid item xs={6}>
              <TextField
                label="Receive No"
                value={formData.heading.receiveNo}
                fullWidth
                size="small"
                onChange={(e) =>
                  handleHeadingChange("receiveNo", e.target.value)
                }
                disabled
              />
            </Grid>
            <Grid item xs={6}>
              <TextField
                label="Date"
                type="date"
                value={formData.heading.date}
                fullWidth
                size="small"
                InputLabelProps={{ shrink: true }}
                onChange={(e) => handleHeadingChange("date", e.target.value)}
              />
            </Grid>
            <Grid item xs={6}>
              <TextField
                label="Supplier ID"
                value={formData.heading.supplierId}
                fullWidth
                size="small"
                onChange={(e) =>
                  handleHeadingChange("supplierId", e.target.value)
                }
              />
              {formData.heading.supplierName && (
                <Typography variant="body2" color="textSecondary" mt={1}>
                  {formData.heading.supplierName}
                </Typography>
              )}
            </Grid>
            <Grid item xs={6}>
              <TextField
                label="Store"
                value={formData.heading.store}
                fullWidth
                size="small"
                onChange={(e) => handleHeadingChange("store", e.target.value)}
              />
            </Grid>

            <Grid item xs={6}>
              <TextField
                label="Challan No"
                value={formData.heading.challanNo}
                fullWidth
                size="small"
                onChange={(e) =>
                  handleHeadingChange("challanNo", e.target.value)
                }
              />
            </Grid>
            <Grid item xs={6}>
              <TextField
                label="Remarks"
                value={formData.heading.remarks}
                fullWidth
                size="small"
                onChange={(e) => handleHeadingChange("remarks", e.target.value)}
              />
            </Grid>
          </Grid>

          {/* Product Section */}
          <Typography variant="h6" mb={2}>
            Product Section
          </Typography>
          {formData.products.map((product, index) => (
            <Grid container spacing={2} alignItems="center" mb={2} key={index}>
              <Grid item xs={4}>
                <TextField
                  label="Product ID"
                  value={product.productId}
                  fullWidth
                  size="small"
                  onChange={(e) =>
                    handleProductChange(index, "productId", e.target.value)
                  }
                />
              </Grid>
              <Grid item xs={3}>
                <TextField
                  label="Quantity"
                  type="number"
                  value={product.quantity}
                  fullWidth
                  size="small"
                  onChange={(e) =>
                    handleProductChange(index, "quantity", e.target.value)
                  }
                />
              </Grid>
              <Grid item xs={3}>
                <TextField
                  label="Rate"
                  type="number"
                  value={product.rate}
                  fullWidth
                  size="small"
                  onChange={(e) =>
                    handleProductChange(index, "rate", e.target.value)
                  }
                />
              </Grid>
              <Grid item xs={1}>
                <Button
                   onClick={(e) =>
                    handleRemoveProduct(index)
                  }
                  startIcon={<MdDeleteForever style={{ fontSize: "1.5rem" }} /> }
                  variant="outlined"
                  sx={{
                    minWidth: 0,
                    padding: 0, 
                    border: "none", 
                  }}
                >
                  {/* Icon-only Button */}
                </Button>
              </Grid>
              <Grid item xs={1}>
              <Button
                onClick={handleAddProduct}
                startIcon={<MdAddCircleOutline style={{ fontSize: "1.5rem" }}/>}
                variant="outlined"
                sx={{
                  minWidth: 0,
                  padding: 0, 
                  border: "none", 
                }}
              >
              </Button>
              </Grid>
            </Grid>
          ))}

          {/* Submit Button */}
          <Box mt={4} textAlign="right">
            <Button
              type="submit"
              variant="contained"
              color="success"
              size="small"
            >
              Submit
            </Button>
          </Box>
        </form>
      </Box>
    </Modal>
  );
}
