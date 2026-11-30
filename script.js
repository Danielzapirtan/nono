function sols(notamea, dorinta, count) {
	const limin = dorinta - 0.5;
	const average = limin * (count + 1) - notamea;
	const minnot = Math.floor(average / count);
	const mult=Math.ceil(average - minnot * count);
	return [ notamea, dorinta, count, minnot, mult, ];
}

const nota = document.getElementById("nota");
const dorintaMedie = document.getElementById("dorinta");
const countNote = document.getElementById("nr-note");
const note = document.getElementById("note");

function renderNoSolutions() {
	note.innerHTML = ``;
	note.innerHTML += `Nu exista solutii cu aceste date de intrare. Modificati va rugam cel putin una dintre cele 3 date introduse.`;
}

function renderSolutions(sol) {
	note.innerHTML = `<p>`;
	note.innerHTML += `Total note: `;
	note.innerHTML += `${sol[0]} `;
	for (let i = 0; i < sol[4]; i++)
		note.innerHTML += `${sol[3] + 1} `;
	for (let i = 0; i < sol[2] - sol[4]; i++)
		note.innerHTML += `${sol[3]} `;
	const media = (sol[0] + (sol[3] + 1) * sol[4] + sol[3] * (sol[2] - sol[4])) / (parseFloat(sol[2]) + 1);
	note.innerHTML += `(media: ${media.toFixed(2)})</p>`;
}

function renderResults() {
	const myNota = parseInt(nota.value);
	const myDorinta = parseInt(dorintaMedie.value);
	const myCountNote = parseInt(countNote.value);
	const sol = sols(myNota, myDorinta, myCountNote);
	const maxNota = 10;
	if (false && (sol[3] > maxNota || ((sol[3] === maxNota) && (sol[4] !== 0))))
		renderNoSolutions();
	else
		renderSolutions(sol);
}

nota.addEventListener("change", (event) => {
	event.preventDefault();
	renderResults();
});

dorintaMedie.addEventListener("change", (event) => {
	event.preventDefault();
	renderResults();
});

countNote.addEventListener("change", (event) => {
	event.preventDefault();
	renderResults();
});

renderResults();

