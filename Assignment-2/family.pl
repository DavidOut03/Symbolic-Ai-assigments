%A typical family database.
male(joost).
male(sacha).
male(leon).
male(merlijn).
male(peter).
female(sofie).
female(sandrine).

parent(joost,sacha).
parent(joost,leon).
parent(sandrine,sacha).
parent(sandrine,leon).
parent(fien,sofie).
parent(fien,merlijn).
parent(peter,fien).
parent(peter,joost).

%               Peter (M)
%                   |
%     -----------------------------------
%     |                                 |
%   Joost (M)   Sandrine (F)          Fien (?)
%     |             |                   |     
%  ------------------               -------------
%   |           |                   |           |
% Sacha (M)   Leon (M)            Sofie (F)    Merlijn (M)

% Fien for example does not have a sex defined so sibling is used here
sibling(X, Y):- parent(Z, X), parent(Z, Y), X \= Y.
brother(X, Y):- sibling(X, Y), male(X).
sister(X, Y):- sibling(X, Y), female(X).

cousin(X, Y) :- male(X), parent(Z, X), parent(U, Y), brother(Z, U).
cousin(X, Y) :- male(X), parent(Z, X), parent(U, Y), sister(Z, U).

% Direct ancestor
ancestor(X, Y):- parent(X, Y).
ancestor(X, Y):- parent(Z, Y), ancestor(X, Z).

% X is ancestor of Y
family(X, Y):- ancestor(X, Y).

% Y is ancestor of X
family(X, Y):- ancestor(Y, X). 

% They have a common ancestor
family(X, Y):- ancestor(Z, X), ancestor(Z, Y), X \= Y.


