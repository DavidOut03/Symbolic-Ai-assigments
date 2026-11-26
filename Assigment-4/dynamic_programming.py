#!/usr/bin/env python3
"""
Dynamic Programming
Practical for course 'Symbolic AI'
2020, Leiden University, The Netherlands
By Thomas Moerland
"""


from collections.abc import Callable
from posix import stat

import numpy as np
from numpy._typing import NDArray

from world import World
import time


class Dynamic_Programming:

    def __init__(self):
        self.V_s = None # will store a potential value solution table
        self.Q_sa = None # will store a potential action-value solution table

    @staticmethod
    def calculate_next_state_value(next_state_value: float, reward: int, gamma: float = 1) -> float:
        """Calculates the new value of a state when you have taken a certain action and got a reward."""
        return gamma * next_state_value + reward


    @staticmethod
    def get_improvement(old_state_value: float, new_state_value: float, last_improvement: float) -> float:
        """Updates the improvement value"""
        return max(abs(new_state_value - old_state_value), last_improvement)

    @staticmethod
    def run_improvement_loop(f: Callable[[float], float], theta: float = 0.001, name: str = "Value iteration"):
        """Runs f until its improvement (max change) drops to theta or below."""

        improvement, iteration = float('inf'), 0
        loop_start = time.perf_counter()

        while improvement > theta:
            t0 = time.perf_counter()

            improvement = f(0)
            iteration += 1

            print(f"[{name}] iter {iteration:4d} | Δ = {improvement:.6f} | "
                  f"{time.perf_counter() - t0:.3f}s (total {time.perf_counter() - loop_start:.2f}s)")

        total = time.perf_counter() - loop_start
        print(f"[{name}] converged after {iteration} iterations in {total:.2f}s ")



    def value_iteration(self, env: World, gamma = 1.0, theta=0.001):
        ''' Executes value iteration on env.
        gamma is the discount factor of the MDP
        theta is the acceptance threshold for convergence '''

        print("Starting Value Iteration (VI)")
        # initialize value table
        V_s = np.zeros(env.n_states)

        def improvement_loop(improvement: float) -> float:
            # Check for every state / position on the board which action is the best.
            #       #################
            #       # v v > v # G < #
            #       # v v > v # # ^ #
            #       # > > > > v # ^ #
            #       # ^ > > > v # ^ #
            #       # ^ > > > v > ^ #
            #       # ###############

            for state_index in range(env.n_states):
                old_value = V_s[state_index]
                action_values = self.calculate_action_values(V_s, state_index, env, gamma)
                new_value = np.max(action_values)

                V_s[state_index] = new_value
                improvement = self.get_improvement(old_value, new_value, improvement)

            return improvement


        self.run_improvement_loop(improvement_loop, theta, "Value iteration")
        self.V_s = V_s

    @staticmethod
    def calculate_action_values(V_s: NDArray[np.float64], current_state: int, env: World, gamma: float = 1.0):
        actions = env.actions;
        size = len(actions)
        values = np.zeros(size)

        for action_id in range(size):
            action = actions[action_id]
            next_state_id, reward = env.transition_function(current_state, action)
            values[action_id] = Dynamic_Programming.calculate_next_state_value(V_s[next_state_id], reward, gamma)

        return values


    def Q_value_iteration(self, env: World, gamma: float = 1.0, theta: float =0.001):
        ''' Executes Q-value iteration on env.
        gamma is the discount factor of the MDP
        theta is the acceptance threshold for convergence '''

        print("Starting Q-value Iteration (QI)")
        # initialize state-action value table
        Q_sa = np.zeros([env.n_states,env.n_actions])

        def improvement_loop(improvement: float) -> float:
            for state_id in range(env.n_states):
               state = env.states[state_id]

               for action_id in range(env.n_actions):
                   action = env.actions[action_id]
                   next_state_id, reward = env.transition_function(state, action)

                   next_state_row = Q_sa[next_state_id]
                   next_state_value = np.max(next_state_row)

                   new_value = self.calculate_next_state_value(next_state_value, reward, gamma)
                   old_value = Q_sa[state_id][action_id]

                   Q_sa[state_id][action_id] = new_value
                   improvement = self.get_improvement(old_value, new_value, improvement)

            return improvement

        self.run_improvement_loop(improvement_loop, theta, "Q-value iteration")
        self.Q_sa = Q_sa



    def execute_policy(self,env: World,table='V'):
        ## Execute the greedy action, starting from the initial state
        env.reset_agent()
        print("Start executing. Current map:")
        env.print_map()
        while not env.terminal:
            current_state = env.get_current_state() # this is the current state of the environment, from which you will act
            available_actions: NDArray[np.str_] = env.actions

            # Compute action values
            if table == 'V' and self.V_s is not None:
                greedy_action = available_actions[np.argmax(self.calculate_action_values(self.V_s, current_state, env))]

            elif table == 'Q' and self.Q_sa is not None:
                greedy_action = available_actions[np.argmax(self.Q_sa[current_state])]
            else:
                print("No optimal value table was detected. Only manual execution possible.")
                greedy_action = None


            # ask the user what he/she wants
            while True:
                if greedy_action is not None:
                    print(f'Greedy action= {greedy_action}')
                    your_choice = input('Choose an action by typing it in full, then hit enter. Just hit enter to execute the greedy action:')
                else:
                    your_choice = input(f'Choose an action by typing it in full, then hit enter. Available are {env.actions}')

                if your_choice == "" and greedy_action is not None:
                    executed_action = greedy_action
                    env.act(executed_action)
                    break
                else:
                    try:
                        executed_action = your_choice
                        env.act(executed_action)
                        break
                    except:
                        print(f'{your_choice} is not a valid action. Available actions are {env.actions}. Try again')
            print(f"Executed action: {executed_action}")
            print("--------------------------------------\nNew map:")
            env.print_map()
        print("Found the goal! Exiting \n ...................................................................... ")


def get_greedy_index(action_values):
    ''' Own variant of np.argmax, since np.argmax only returns the first occurence of the max.
    Optional to uses '''
    return np.where(action_values == np.max(action_values))

if __name__ == '__main__':
    env = World('prison_58.txt')
    DP = Dynamic_Programming()

    # Run value iteration
    input('Press enter to run value iteration')
    optimal_V_s = DP.value_iteration(env)
    input('Press enter to start execution of optimal policy according to V')
    DP.execute_policy(env, table='V') # execute the optimal policy

    # Once again with Q-values:
    input('Press enter to run Q-value iteration')
    optimal_Q_sa = DP.Q_value_iteration(env)
    input('Press enter to start execution of optimal policy according to Q')
    DP.execute_policy(env, table='Q') # execute the optimal policy
