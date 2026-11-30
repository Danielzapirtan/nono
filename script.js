function sols(notamea, dorinta, count) {
	limin=dorinta-0.5;
	average=limin*(count+1)-notamea;
	minnot=Math.floor(average/count);
	mult=Math.ceil(average-minnot*count);
	console.log(`ai ${notamea} doresti ${dorinta} ia ${count} note din care ${mult} de ${minnot + 1} si ${count-mult} de ${minnot}`);
}

sols(6, 9, 3);
