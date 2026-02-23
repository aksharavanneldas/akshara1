const board = document.getElementById('board');
const player = document.getElementById('player');
const rollBtn = document.getElementById('roll-btn');
const status = document.getElementById('status');
const diceDisplay = document.getElementById('dice-result');

let currentPos = 1;

// Define Snakes and Ladders {StartSquare: EndSquare}
const portals = {
    // Ladders
    4: 14, 9: 31, 20: 38, 28: 84, 40: 59, 
    // Snakes
    17: 7, 54: 34, 62: 18, 87: 24, 99: 1
};

function createBoard() {
    // We loop backwards from 9 to 0 to start building from the top
    for (let row = 9; row >= 0; row--) {
        for (let col = 0; col < 10; col++) {
            const cell = document.createElement('div');
            cell.className = 'cell';
            
            // Logic for Boustrophedon (zigzag) numbering
            let id;
            if (row % 2 === 0) {
                id = (row * 10) + (col + 1);
            } else {
                id = (row * 10) + (10 - col);
            }
            
            cell.id = `cell-${id}`;
            cell.innerText = id;

            if (portals[id]) {
                cell.classList.add(portals[id] > id ? 'ladder-tile' : 'snake-tile');
            }
            board.appendChild(cell);
        }
    }
}

function updatePlayerPosition() {
    const targetCell = document.getElementById(`cell-${currentPos}`);
    player.style.left = `${targetCell.offsetLeft}px`;
    player.style.top = `${targetCell.offsetTop}px`;
}

function rollDice() {
    const roll = Math.floor(Math.random() * 6) + 1;
    diceDisplay.innerText = getDiceIcon(roll);
    
    if (currentPos + roll <= 100) {
        currentPos += roll;
        status.innerText = `You moved to ${currentPos}`;
        updatePlayerPosition();

        // Check for Snake or Ladder after movement animation
        setTimeout(() => {
            if (portals[currentPos]) {
                const isLadder = portals[currentPos] > currentPos;
                status.innerText = isLadder ? "Up the ladder! 🪜" : "Down the snake! 🐍";
                currentPos = portals[currentPos];
                updatePlayerPosition();
            }

            if (currentPos === 100) {
                status.innerText = "🎉 Winner Winner!";
                rollBtn.disabled = true;
            }
        }, 600);
    } else {
        status.innerText = `Too high! You need ${100 - currentPos} to win.`;
    }
}

function getDiceIcon(num) {
    const icons = ["⚀", "⚁", "⚂", "⚃", "⚄", "⚅"];
    return icons[num - 1];
}

// Initialize
createBoard();
updatePlayerPosition();
rollBtn.addEventListener('click', rollDice);