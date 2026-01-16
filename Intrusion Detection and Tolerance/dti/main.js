const web3 = new Web3(window.ethereum);

// Contract addresses   
const defi_contractAddress = "0xaABadd1B4A5112C153Bbd9B21e6Bd96a5d6989d2";
const nft_contractAddress = "0xC477fA9BF9A8Ec808Cb57fBe1415807bC9DCfDFC";

// Importing ABIs
import { defi_abi } from "./abi_decentralized_finance.js";
import { nft_abi } from "./abi_nft.js";

// Creating contract instances
const defi_contract = new web3.eth.Contract(defi_abi, defi_contractAddress);
const nft_contract = new web3.eth.Contract(nft_abi, nft_contractAddress);

async function connectMetaMask() {
    if (window.ethereum) {
        try {
            const accounts = await window.ethereum.request({
                method: "eth_requestAccounts",
            });
            console.log("Connected account:", accounts[0]);
        } catch (error) {
            console.error("Error connecting to MetaMask:", error);
        }
    } else {
        console.error("MetaMask not found. Please install the MetaMask extension.");
    }
}

// Set the exchange rate (owner only)
async function setRateEthToDex(newRate) {
    const accounts = await web3.eth.getAccounts();
    try {
        await defi_contract.methods.setDexSwapRate(newRate).send({ from: accounts[0] });
        console.log("Exchange rate set to:", newRate);
    } catch (error) {
        console.error("Error setting exchange rate:", error);
    }
}

// Buy DEX tokens in Wei
async function buyDex(amountInWei) {
    const accounts = await web3.eth.getAccounts();
    try {
        await defi_contract.methods.buyDex().send({ from: accounts[0], value: amountInWei });
        console.log("Bought DEX tokens for:", amountInWei, "Wei");
    } catch (error) {
        console.error("Error buying DEX tokens:", error);
    }
}

// Get user's DEX token balance
async function getDex() {
    const accounts = await web3.eth.getAccounts();
    try {
        const balance = await defi_contract.methods.balanceOf(accounts[0]).call();
        console.log("DEX balance:", web3.utils.fromWei(balance, 'ether'));
        document.getElementById('dexBalance').innerText = `DEX Balance: ${web3.utils.fromWei(balance, 'ether')} DEX`;
    } catch (error) {
        console.error("Error getting DEX balance:", error);
    }
}

// Get the current DEX swap rate
async function getRateEthToDex() {
    try {
        const rate = await defi_contract.methods.dexSwapRate().call();
        console.log("Current DEX swap rate:", rate);
        document.getElementById('currentRate').innerText = `Current DEX swap rate: ${rate}`;
    } catch (error) {
        console.error("Error getting DEX swap rate:", error);
    }
}

// Sell DEX tokens
async function sellDex(amountInDex) {
    const accounts = await web3.eth.getAccounts();
    try {
        await defi_contract.methods.sellDex(web3.utils.toWei(amountInDex, 'ether')).send({ from: accounts[0] });
        console.log("Sold DEX tokens:", amountInDex);
    } catch (error) {
        console.error("Error selling DEX tokens:", error);
    }
}

// Loan DEX tokens
async function loan(dexAmount, duration) {
    const accounts = await web3.eth.getAccounts();
    try {
        await defi_contract.methods.loan(web3.utils.toWei(dexAmount, 'ether'), duration).send({ from: accounts[0] });
        console.log("Loan created with DEX amount:", dexAmount, "and duration:", duration);
    } catch (error) {
        console.error("Error creating loan:", error);
    }
}

// Listen to loan creation events
async function listenToLoanCreation() {
    defi_contract.events.loanCreated()
        .on("data", event => {
            const { borrower, amount, deadline } = event.returnValues;
            console.log(`Loan created - Borrower: ${borrower}, Amount: ${amount}, Deadline: ${deadline}`);
        })
        .on("error", error => {
            console.error("Error listening to loan creation events:", error);
        });
}

// Check the status of created loans every 10 minutes
async function checkLoanStatus() {
    const accounts = await web3.eth.getAccounts();
    try {
        const loanCounter = await defi_contract.methods.loanCounter().call();
        for (let loanId = 1; loanId <= loanCounter; loanId++) {
            await defi_contract.methods.checkLoan(loanId).send({ from: accounts[0] });
        }
        console.log("Checked loan statuses");
    } catch (error) {
        console.error("Error checking loan statuses:", error);
    }
}


async function returnLoan(loanId, ethAmount) {
    const accounts = await web3.eth.getAccounts();
    try {
        await defi_contract.methods.returnLoan(loanId).send({ from: accounts[0], value: ethAmount });
        console.log(`Returned loan with ID ${loanId}`);
    } catch (error) {
        console.error("Error returning loan:", error);
    }
}

async function getEthTotalBalance() {
    const accounts = await web3.eth.getAccounts();
    try {
        const balance = await defi_contract.methods.getBalance().call({ from: accounts[0] });
        console.log("Total ETH balance in contract:", web3.utils.fromWei(balance, 'ether'), "ETH");
        document.getElementById('ethBalance').innerText = `Total ETH in contract: ${web3.utils.fromWei(balance, 'ether')} ETH`;
    } catch (error) {
        console.error("Error getting contract ETH balance:", error);
    }
}


async function getAvailableNfts() {
    console.log("getAvailableNfts function called");  
    const accounts = await web3.eth.getAccounts();
    try {
        const mintedTokenURIs = await nft_contract.methods.getMintedTokensWithURIs().call({ from: accounts[0] });
        console.log("Minted Token URIs:", mintedTokenURIs);  
        document.getElementById('availableNfts').innerText = `Available NFTs: ${mintedTokenURIs.join(', ')}`;
    } catch (error) {
        console.error("Error getting available NFTs:", error);
    }
}

async function makeLoanRequestByNft(nftContractAddress, nftId, loanAmount, duration) {
    const accounts = await web3.eth.getAccounts();
    try {
        await defi_contract.methods.makeLoanRequestByNft(nftContractAddress, nftId, loanAmount, duration).send({ from: accounts[0] });
        console.log(`Made loan request with NFT ID ${nftId} for amount ${loanAmount} and duration ${duration}`);
    } catch (error) {
        console.error("Error making loan request by NFT:", error);
    }
}

async function cancelLoanRequestByNft(nftContractAddress, nftId) {
    const accounts = await web3.eth.getAccounts();
    try {
        await defi_contract.methods.cancelLoanRequestByNft(nftContractAddress, nftId).send({ from: accounts[0] });
        console.log(`Cancelled loan request with NFT ID ${nftId}`);
    } catch (error) {
        console.error("Error cancelling loan request by NFT:", error);
    }
}

async function loanByNft(nftContractAddress, nftId, ethAmount) {
    const accounts = await web3.eth.getAccounts();
    try {
        await defi_contract.methods.loanByNft(nftContractAddress, nftId).send({
            from: accounts[0],
            value: web3.utils.toWei(ethAmount, 'ether')
        });
        console.log("Fulfilled loan request using NFT with ID:", nftId, "and amount:", ethAmount, "ETH");
    } catch (error) {
        console.error("Error fulfilling loan request using NFT:", error);
    }
}

setInterval(checkLoanStatus, 10 * 60 * 1000);

window.onload = getAvailableNfts;
window.connectMetaMask = connectMetaMask;
window.buyDex = buyDex;
window.getDex = getDex;
window.sellDex = sellDex;
window.loan = loan;
window.returnLoan = returnLoan;
window.getEthTotalBalance = getEthTotalBalance;
window.setRateEthToDex = setRateEthToDex;
window.getRateEthToDex = getRateEthToDex;
window.makeLoanRequestByNft = makeLoanRequestByNft;
window.cancelLoanRequestByNft = cancelLoanRequestByNft;
window.loanByNft = loanByNft;
window.checkLoan = checkLoan;
window.listenToLoanCreation = listenToLoanCreation;
window.getAvailableNfts = getAvailableNfts;
//window.getTotalBorrowedAndNotPaidBackEth = getTotalBorrowedAndNotPaidBackEth;
window.checkLoanStatus = checkLoanStatus;