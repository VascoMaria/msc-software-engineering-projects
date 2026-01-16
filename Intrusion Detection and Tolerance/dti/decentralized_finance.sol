// SPDX-License-Identifier: MIT
pragma solidity ^0.8.17;

import "@openzeppelin/contracts/token/ERC20/ERC20.sol";
import "@openzeppelin/contracts/token/ERC721/IERC721.sol";

contract DecentralizedFinance is ERC20 {
    address public owner;
    uint256 public maxLoanDuration = 7 days;
    uint256 public dexSwapRate = 1000000000000000;
    uint256 public balance;

    struct Loan {
        uint256 deadline;
        uint256 amount;
        address lender;
        address borrower;
        bool isBasedNft;
        IERC721 nftContract;
        uint256 nftId;
    }

    uint256 private loanCounter;
    mapping(uint256 => Loan) public loans;

    modifier onlyOwner() {
        require(msg.sender == owner, "Only owner can call this function");
        _;
    }

    event loanCreated(
        address indexed borrower,
        uint256 amount,
        uint256 deadline
    );

    constructor() ERC20("DEX", "DEX") {
        _mint(address(this), 10**18); 
        owner = msg.sender; 
        balance = 0; 
        loanCounter = 0; 
    }

    function updateDexSwapRate() internal {
        uint256 dexBalance = balanceOf(address(this));
        uint256 ethBalance = address(this).balance;

        
        if (dexBalance > ethBalance) {
            dexSwapRate = (dexSwapRate * 995) / 1000; 
        } else {
            dexSwapRate = (dexSwapRate * 1005) / 1000; 
        }
    }

    function buyDex() external payable {
        require(msg.value > 0, "You need to send some Ether");

        uint256 dexAmount = (msg.value * 1 ether) / dexSwapRate;
        require(
            balanceOf(address(this)) >= dexAmount,
            "Not enough DEX tokens in the contract"
        );

        _transfer(address(this), msg.sender, dexAmount);
        balance += msg.value;

        updateDexSwapRate();
    }

    function sellDex(uint256 dexAmount) external {
        require(dexAmount > 0, "You need to sell some DEX tokens");

        uint256 ethAmount = (dexAmount * dexSwapRate) / 1 ether;
        require(
            address(this).balance >= ethAmount,
            "Not enough ETH in the contract"
        );

        
        _transfer(msg.sender, address(this), dexAmount);
        
        payable(msg.sender).transfer(ethAmount);
        balance -= ethAmount;

        updateDexSwapRate();
    }

    function loan(uint256 dexAmount, uint256 duration)
        external
        returns (uint256)
    {
        require(dexAmount > 0, "You need to stake some DEX tokens");
        uint256 deadline = block.timestamp + duration;
        require(
            deadline <= block.timestamp + maxLoanDuration,
            "Duration exceeds maximum loan duration"
        );

        
        uint256 initialEthValue = (dexAmount * dexSwapRate) / 1 ether;

        
        uint256 timeFactor = ((block.timestamp + maxLoanDuration - deadline) *
            1 ether) / maxLoanDuration;
        uint256 adjustedEthValue = (initialEthValue * timeFactor) / 1 ether;

        
        uint256 loanValue = adjustedEthValue / 2;
        require(
            address(this).balance >= loanValue,
            "Not enough ETH in the contract"
        );

        
        _transfer(msg.sender, address(this), dexAmount);

        
        loanCounter++;
        loans[loanCounter] = Loan({
            deadline: deadline,
            amount: loanValue,
            lender: address(this),
            borrower: msg.sender,
            isBasedNft: false,
            nftContract: IERC721(address(0)),
            nftId: 0
        });

        
        payable(msg.sender).transfer(loanValue);

        emit loanCreated(msg.sender, loanValue, deadline);
        updateDexSwapRate();

        return loanCounter;
    }

    function returnLoan(uint256 loanId) external payable {
        Loan storage loantmp = loans[loanId];
        require(
            loantmp.borrower == msg.sender,
            "Only the borrower can repay the loan"
        );
        require(
            block.timestamp <= loantmp.deadline,
            "Loan repayment period has expired"
        );
        require(loantmp.amount > 0, "Loan is already repaid");
        require(msg.value > 0, "You need to send some Ether");

        uint256 repaymentAmount = msg.value;
        uint256 maxRepaymentAmount = loantmp.amount;

       
        if (repaymentAmount > maxRepaymentAmount) {
            repaymentAmount = maxRepaymentAmount;
        }

        
        uint256 dexToReturn = (repaymentAmount * 2 * 1 ether) / dexSwapRate; 

        
        loantmp.amount -= repaymentAmount;

        
        _transfer(address(this), loantmp.borrower, dexToReturn);

        
        if (loantmp.isBasedNft) {
            
            payable(loantmp.lender).transfer(repaymentAmount);
        } else {
            
            balance += repaymentAmount;
        }

        
        if (loantmp.amount == 0) {
            if (loantmp.isBasedNft) {
                loantmp.nftContract.transferFrom(
                    address(this),
                    loantmp.borrower,
                    loantmp.nftId
                );
            }
            delete loans[loanId];
        }

        updateDexSwapRate();
    }

    function getBalance() public view onlyOwner returns (uint256) {
        return address(this).balance;
    }

    function setDexSwapRate(uint256 rate) external onlyOwner {
        dexSwapRate = rate;
    }

    function getDexBalance() public view returns (uint256) {
        return balanceOf(msg.sender);
    }

    function makeLoanRequestByNft(
        IERC721 nftContract,
        uint256 nftId,
        uint256 loanAmount,
        uint256 duration
    ) external returns (uint256) {
        require(
            nftContract.ownerOf(nftId) == msg.sender,
            "You must own the NFT"
        );
        require(loanAmount > 0, "Loan amount must be greater than 0");
        uint256 deadline = block.timestamp + duration;
        require(
            deadline <= block.timestamp + maxLoanDuration,
            "Duration exceeds maximum loan duration"
        );

        
        nftContract.transferFrom(msg.sender, address(this), nftId);

        
        loanCounter++;
        loans[loanCounter] = Loan({
            deadline: deadline,
            amount: loanAmount,
            lender: address(0),
            borrower: msg.sender,
            isBasedNft: true,
            nftContract: nftContract,
            nftId: nftId
        });

        emit loanCreated(msg.sender, loanAmount, deadline);

        return loanCounter;
    }

    function cancelLoanRequestByNft(IERC721 nftContract, uint256 nftId)
        external
    {
        uint256 loanId;
        bool loanFound = false;
        Loan storage loantmp;

        
        for (uint256 i = 1; i <= loanCounter; i++) {
            loantmp = loans[i];
            if (
                loantmp.isBasedNft &&
                loantmp.nftContract == nftContract &&
                loantmp.nftId == nftId &&
                loantmp.borrower == msg.sender &&
                loantmp.lender == address(0)
            ) {
                loanId = i;
                loanFound = true;
                break;
            }
        }

        require(loanFound, "Loan request not found or not cancellable");

        loantmp = loans[loanId];

        
        nftContract.transferFrom(address(this), msg.sender, nftId);

        
        delete loans[loanId];
    }

    function loanByNft(IERC721 nftContract, uint256 nftId) external payable {
        uint256 loanId;
        bool loanFound = false;
        Loan storage loantmp;

        
        for (uint256 i = 1; i <= loanCounter; i++) {
            loantmp = loans[i];
            if (
                loantmp.isBasedNft &&
                loantmp.nftContract == nftContract &&
                loantmp.nftId == nftId &&
                loantmp.lender == address(0)
            ) {
                loanId = i;
                loanFound = true;
                break;
            }
        }

        require(loanFound, "Loan request not found or already fulfilled");
        loantmp = loans[loanId];
        require(
            loantmp.borrower != msg.sender,
            "Borrower cannot be the lender"
        );
        require(
            msg.value >= loantmp.amount,
            "Insufficient ETH to fulfill the loan"
        );

        
        uint256 dexAmountToLock = (loantmp.amount * 2 * 1 ether) / dexSwapRate; 
        require(
            balanceOf(msg.sender) >= dexAmountToLock,
            "Insufficient DEX to lock for the loan"
        );

        
        loantmp.lender = msg.sender;

        
        _transfer(msg.sender, address(this), dexAmountToLock);

        
        payable(loantmp.borrower).transfer(loantmp.amount);

        updateDexSwapRate();

        emit loanCreated(loantmp.borrower, loantmp.amount, loantmp.deadline);
    }

    function checkLoan(uint256 loanId) external {
        Loan storage loantmp = loans[loanId];
        require(
            msg.sender == owner,
            "Only the owner can check the loan status"
        );

        if (block.timestamp > loantmp.deadline && loantmp.amount > 0) {
            

            if (loantmp.isBasedNft) {
                
                loantmp.nftContract.transferFrom(
                    address(this),
                    loantmp.lender,
                    loantmp.nftId
                );
            }

            
            delete loans[loanId];
        }
    }
}