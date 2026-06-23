const { execSync } = require('child_process');
const fs = require('fs');
const path = require('path');

// Printer name
const PRINTER_NAME = 'H30C-Pro';

function checkPrinter() {
  console.log(`Checking status of printer: ${PRINTER_NAME}...`);
  try {
    const output = execSync(`lpoptions -p ${PRINTER_NAME}`).toString();
    console.log("Printer configuration found!");
    const driverMatch = output.match(/printer-make-and-model='([^']+)'/);
    const driver = driverMatch ? driverMatch[1] : 'Unknown';
    console.log(`Current Driver: ${driver}`);
    
    if (driver.includes('Label Printer(4inch)')) {
      console.log("✅ Printer is utilizing the correct driver: Label Printer(4inch)");
    } else {
      console.log(`❌ Printer is NOT utilizing the correct driver. Current: ${driver}`);
      console.log("Attempting to set the correct driver...");
      execSync(`lpadmin -p ${PRINTER_NAME} -m "AiYinEx/Label Printer(4inch).ppd"`);
      console.log("✅ Driver updated to Label Printer(4inch) successfully!");
    }
  } catch (error) {
    console.error(`❌ Error checking printer: ${error.message}`);
    process.exit(1);
  }
}

function printTestLabel() {
  console.log("\nGenerating test print label...");
  const tempDir = __dirname;
  const testTextFile = path.join(tempDir, 'test_print_job.txt');
  
  const labelContent = `
========================================
         HELETT H30C PRO TEST
========================================
Date: ${new Date().toLocaleString()}
Printer Name: ${PRINTER_NAME}
Driver: Label Printer(4inch)
Resolution: 203 DPI

Test Status: SUCCESSFUL
If you can read this, your printer is
connected and using the correct driver!
========================================
`;

  fs.writeFileSync(testTextFile, labelContent.trim() + '\n');
  console.log(`Created test file: ${testTextFile}`);
  
  try {
    console.log(`Sending job to printer ${PRINTER_NAME}...`);
    // Print the text file
    const command = `lp -d ${PRINTER_NAME} "${testTextFile}"`;
    console.log(`Running: ${command}`);
    const result = execSync(command).toString();
    console.log(`CUPS output: ${result.trim()}`);
    console.log("✅ Print job sent successfully!");
  } catch (error) {
    console.error(`❌ Failed to send print job: ${error.message}`);
  } finally {
    // Clean up
    try {
      fs.unlinkSync(testTextFile);
    } catch (_) {}
  }
}

// Print default test page as well
function printDefaultTestPage() {
  console.log("\nAttempting to print CUPS default test page (scaled)...");
  const testPagePath = '/usr/share/cups/data/default-testpage.pdf';
  if (fs.existsSync(testPagePath)) {
    try {
      const command = `lp -d ${PRINTER_NAME} -o fit-to-page "${testPagePath}"`;
      console.log(`Running: ${command}`);
      const result = execSync(command).toString();
      console.log(`CUPS output: ${result.trim()}`);
      console.log("✅ CUPS default test page print job sent successfully!");
    } catch (error) {
      console.error(`❌ Failed to print default test page: ${error.message}`);
    }
  } else {
    console.log("CUPS default test page not found, skipping.");
  }
}

function showQueue() {
  console.log("\n--- Active Print Jobs Queue ---");
  try {
    const output = execSync('lpstat -o').toString();
    console.log(output || "No active jobs (all completed or cleared).");
  } catch (error) {
    console.error(`Error checking queue: ${error.message}`);
  }
}

checkPrinter();
printTestLabel();
printDefaultTestPage();
showQueue();
