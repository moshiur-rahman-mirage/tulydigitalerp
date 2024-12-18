import React from 'react';

const Navbar = () => {
  return (
    <nav className="bg-[#003366] p-4 text-white">
      <div className="flex justify-between items-center">
        {/* <div className="text-lg font-semibold">Tuly Digital Studio</div> */}
         <div className="text-lg font-semibold">BIWTA</div>
        <div className="space-x-4">
          <a href="#" className="hover:text-gray-300">Profile</a>
        </div>
      </div>
    </nav>
  );
};

export default Navbar;
