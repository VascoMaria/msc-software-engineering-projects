execute the program:

Inside library_masterto build the program:
	execute ./gradlew installDist 

Now inside e build/install/library run the 4 necessary servers:
	./smartrun.sh dtiProject.intol.bftmap.BFTMapServer 0
	./smartrun.sh dtiProject.intol.bftmap.BFTMapServer 1
	./smartrun.sh dtiProject.intol.bftmap.BFTMapServer 2
	./smartrun.sh dtiProject.intol.bftmap.BFTMapServer 3

AFTERWARDS having all servers runnign you can run the client:
	./smartrun.sh dtiProject.intol.bftmap.BFTMapInteractiveClient <id>

The id can be any integer of size int, if no id is put it will be created a client with the default id
Afterwards the console will show you all the commands you can run and a brief description of what they do, but they work accordingly with the project Description.
	

One limitation we inserted is that only clients with id 0-2 can create (mint) nft or coins, fot the others all remaining commands works.

Also every client initially will hve an empty nft and coin wallet.
