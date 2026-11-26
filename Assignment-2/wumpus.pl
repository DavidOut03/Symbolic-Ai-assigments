:- retractall(robot(_)).
:- dynamic robot/1.

robot(1).
goal(5).

link(1,2).
link(2,3).

link(3,4).
link(3,6).

link(6, 5).
link(6, 7).

% 1 -------> 2
% ^          |
% |          |
% |          v
% + -------- 3 -------> 4
%            |
%            |
%            v
% 5 <------- 6 -------> 7

move(New):-
  robot(Old),
  adjacent(New),
  Old \= New,
  retract(robot(Old)),
  assertz(robot(New)).

adjacent(L):-
  robot(X),
  link(X, L),
  L \= X.

suggest(L):-
  adjacent(L),
  goal(L).

path(L):- adjacent(L).
path(L):- link(Z, L), path(Z).

route(L) :-
  robot(Current),
  route(Current, L).

route(Plek, [Plek]) :-
  goal(Plek).

route(Plek, [Plek|Rest]) :-
  
  
  
  

list([H|T], H, T).

append([], X, X).
append([X | Y], Z, [X | W]):-append(Y, Z, W).
