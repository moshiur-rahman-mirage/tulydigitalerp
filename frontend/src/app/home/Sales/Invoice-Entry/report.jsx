import React, { useContext, useRef } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { SidebarContext } from "../../../context/SidebarProvider";

import "../ReportCSS.css";

import html2pdf from "html2pdf.js";
import {
  Box,
  Button,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
} from "@mui/material";
import { useReactToPrint } from "react-to-print";
import ReportFooter from "../../../ReusableComponents/ReportFooter";
import { formatDate } from "../../../ReusableComponents/formatFieldValue";

const SalesPrint = () => {
  const location = useLocation();
  const { data } = location.state || {};
  const navigate = useNavigate();
  console.log(data);

  const closePdf = () => {
    navigate("/main/inventory/grn/pogrnentry");
  };

  const zorg = localStorage.getItem("zorg");

  const { sideBarOpen } = useContext(SidebarContext);

  const handlePrint = () => {
    window.print();
  };

  const today = new Date();
  const formattedDate = `${String(today.getDate()).padStart(2, "0")}-${String(
    today.getMonth() + 1
  ).padStart(2, "0")}-${today.getFullYear()} ${String(
    today.getHours()
  ).padStart(2, "0")}:${String(today.getMinutes()).padStart(2, "0")}:${String(
    today.getSeconds()
  ).padStart(2, "0")}`;

  return (
    <>
      <div
        className={`print transition - all duration-500 ${
          sideBarOpen ? "ml-72" : "ml-0"
        }`}
      >
        <div className="report-hide">
          {/* <Button onClick={downloadPDF} sx={{ my: 2 }}>Print Pdf</Button> */}
          <Button onClick={handlePrint} sx={{ my: 2 }}>
            Print
          </Button>
          <Button onClick={closePdf} sx={{ color: "red", my: 2 }}>
            Close
          </Button>
        </div>

        <div className="mx-5 bg-white p-3 rounded-md ">
          <div className="report-header flex justify-center gap-8 items-center">
            <img src="/img/biwta.jpg" alt="" className="w-20 h-20 -ml-20" />
            <div className="">
              <h1 className="text-center font-black text-xl">{zorg}</h1>
              <h3 className="text-center text-md">
                141-143 Motijheel C/A, Dhaka, 1000
              </h3>

              <h4 className="text-center font-bold italic my-4">GRN Report</h4>
            </div>
          </div>

          <div className="report-body">
            <TableContainer sx={{ border: "none", my: 2 }}>
              <TableBody>
                <TableRow>
                  <TableCell
                    className="cell"
                    sx={{
                      border: "none",
                      px: 1,
                      py: 0.6,
                      m: 1,
                      fontSize: "12px",
                      fontWeight: "bold",
                    }}
                  >
                    GRN No
                  </TableCell>
                  <TableCell
                    className="cell"
                    sx={{
                      border: "none",
                      px: 1,
                      py: 0.6,
                      m: 1,
                      fontSize: "12px",
                    }}
                  >
                    : {data[0]?.xgrnnum || ""}
                  </TableCell>
                </TableRow>
                <TableRow>
                  <TableCell
                    className="cell"
                    sx={{
                      border: "none",
                      px: 1,
                      py: 0.6,
                      m: 1,
                      fontSize: "12px",
                      fontWeight: "bold",
                    }}
                  >
                    GRN Date
                  </TableCell>
                  <TableCell
                    className="cell"
                    sx={{
                      border: "none",
                      px: 1,
                      py: 0.6,
                      m: 1,
                      fontSize: "12px",
                    }}
                  >
                    : {formatDate(data[0]?.xgrndate) || ""}
                  </TableCell>
                </TableRow>
                <TableRow>
                  <TableCell
                    className="cell"
                    sx={{
                      border: "none",
                      px: 1,
                      py: 0.6,
                      m: 1,
                      fontSize: "12px",
                      fontWeight: "bold",
                    }}
                  >
                    Tender No
                  </TableCell>
                  <TableCell
                    className="cell"
                    sx={{
                      border: "none",
                      px: 1,
                      py: 0.6,
                      m: 1,
                      fontSize: "12px",
                    }}
                  >
                    : {data[0]?.xtenderno || "N/a"}
                  </TableCell>
                </TableRow>
                <TableRow>
                  <TableCell
                    className="cell"
                    sx={{
                      border: "none",
                      px: 1,
                      py: 0.6,
                      m: 1,
                      fontSize: "12px",
                      fontWeight: "bold",
                    }}
                  >
                    Tender Date
                  </TableCell>
                  <TableCell
                    className="cell"
                    sx={{
                      border: "none",
                      px: 1,
                      py: 0.6,
                      m: 1,
                      fontSize: "12px",
                    }}
                  >
                    : {data[0]?.xtenderdate || "--/--/----"}
                  </TableCell>
                </TableRow>
                <TableRow>
                  <TableCell
                    className="cell"
                    sx={{
                      border: "none",
                      px: 1,
                      py: 0.6,
                      m: 1,
                      fontSize: "12px",
                      fontWeight: "bold",
                    }}
                  >
                    GRN Status
                  </TableCell>
                  <TableCell
                    className="cell"
                    sx={{
                      border: "none",
                      px: 1,
                      py: 0.6,
                      m: 1,
                      fontSize: "12px",
                    }}
                  >
                    : {data[0]?.xstatus || ""}
                  </TableCell>
                </TableRow>
                <TableRow>
                  <TableCell
                    className="cell"
                    sx={{
                      border: "none",
                      px: 1,
                      py: 0.6,
                      m: 1,
                      fontSize: "12px",
                      fontWeight: "bold",
                    }}
                  >
                    Store
                  </TableCell>
                  <TableCell
                    className="cell"
                    sx={{
                      border: "none",
                      px: 1,
                      py: 0.6,
                      m: 1,
                      fontSize: "12px",
                    }}
                  >
                    : {data[0]?.xwhname || ""}
                  </TableCell>
                </TableRow>
                <TableRow>
                  <TableCell
                    className="cell"
                    sx={{
                      border: "none",
                      px: 1,
                      py: 0.6,
                      m: 1,
                      fontSize: "12px",
                      fontWeight: "bold",
                    }}
                  >
                    GRN Note
                  </TableCell>
                  <TableCell
                    className="cell"
                    sx={{
                      border: "none",
                      px: 1,
                      py: 0.6,
                      m: 1,
                      fontSize: "12px",
                    }}
                  >
                    : {data[0]?.xnote || ""}
                  </TableCell>
                </TableRow>
              </TableBody>
            </TableContainer>

            <TableContainer>
              <Table sx={{ width: "100%" }}>
                <TableHead>
                  <TableRow>
                    <TableCell className="cell" sx={{ m: 1, px: 1, py: 0.5 }}>
                      Sl No
                    </TableCell>
                    <TableCell className="cell" sx={{ m: 1, px: 1, py: 0.5 }}>
                      Code
                    </TableCell>
                    <TableCell className="cell" sx={{ m: 1, px: 1, py: 0.5 }}>
                      Description
                    </TableCell>
                    <TableCell className="cell" sx={{ m: 1, px: 1, py: 0.5 }}>
                      Unit
                    </TableCell>
                    <TableCell className="cell" sx={{ m: 1, px: 1, py: 0.5 }}>
                      Received Qty
                    </TableCell>
                  </TableRow>
                </TableHead>
                <TableBody>
                  {data.map((detail, index) => (
                    <TableRow key={index}>
                      <TableCell className="cell" sx={{ m: 1, px: 1, py: 0.5 }}>
                        {index + 1}
                      </TableCell>
                      <TableCell className="cell" sx={{ m: 1, px: 1, py: 0.5 }}>
                        {detail.xitem || ""}
                      </TableCell>
                      <TableCell className="cell" sx={{ m: 1, px: 1, py: 0.5 }}>
                        {detail.xitemname || ""}
                      </TableCell>
                      <TableCell className="cell" sx={{ m: 1, px: 1, py: 0.5 }}>
                        {detail.xunit || ""}
                      </TableCell>
                      <TableCell className="cell" sx={{ m: 1, px: 1, py: 0.5 }}>
                        {detail.xqtygrn || ""}
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </TableContainer>

            <div className="flex-grow"></div>
            {/* <div className='grid grid-cols-4 items-end gap-2 report-signatory'>
                            <div className='mb-10'>
                                <pre className='font-roboto text-sm'>
                                    {data[0].xprepdesc}
                                </pre>

                                <p className="font-bold my-2 py-2 border-t-2">Preparer</p>
                            </div>
                        </div> */}
          </div>

          <ReportFooter></ReportFooter>
        </div>
      </div>
    </>
  );
};

export default SalesPrint;
