package data;

import java.util.List;
import java.util.Optional;

public class NullCheckJumpTestData {

    static class Order {
        Order parent;

        void ship() {
        }

        String label() {
            return "";
        }
    }

    static class NotFoundException extends RuntimeException {
        NotFoundException(long id) {
            super("order " + id);
        }
    }

    interface Repository {
        Order find(long id);

        Optional<Order> findByName(String name);
    }

    Order cached;

    void returnVoid(Repository repository, long id) {
        Order order = repository.find(id);
        if (order == null) {
            return;
        }
        order.ship();
    }

    void returnVoidWithoutBraces(Repository repository, long id) {
        Order order = repository.find(id);
        if (order == null) return;
        order.ship();
    }

    String returnNull(Repository repository, long id) {
        Order order = repository.find(id);
        if (order == null) {
            return null;
        }
        return order.label();
    }

    String returnValueFromOptionalOrElseNull(Repository repository, String name) {
        Order order = repository.findByName(name).orElse(null);
        if (order == null) {
            return "unknown";
        }
        return order.label();
    }

    int returnValue(Repository repository, long id) {
        Order order = repository.find(id);
        if (order == null) {
            return -1;
        }
        return order.label().length();
    }

    String throwNotFound(Repository repository, long id) {
        Order order = repository.find(id);
        if (order == null) {
            throw new NotFoundException(id);
        }
        return order.label();
    }

    String returnNullAfterFieldRead() {
        Order current = cached;
        if (current == null) {
            return null;
        }
        return current.label();
    }

    String throwIllegalState(Repository repository, long id) {
        Order order = repository.find(id);
        if (order == null) {
            throw new IllegalStateException("order is missing");
        }
        return order.label();
    }

    void requireParameter(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("order is required");
        }
        order.ship();
    }

    void skipMissing(Repository repository, List<Long> ids) {
        for (long id : ids) {
            Order order = repository.find(id);
            if (order == null) {
                continue;
            }
            order.ship();
        }
    }

    void stopAtMissing(Repository repository, List<Long> ids) {
        for (long id : ids) {
            Order order = repository.find(id);
            if (order == null) {
                break;
            }
            order.ship();
        }
    }

    void fromFieldAndElement(Order[] orders) {
        Order current = cached;
        if (current == null) {
            return;
        }
        Order first = orders[0];
        if (first == null) {
            return;
        }
        current.ship();
        first.ship();
    }

    void parameterAndFieldGuards(Order order, Order other) {
        if (order == null) {
            return;
        }
        if (other.parent == null) return;
        order.ship();
    }

    void guardAfterAnotherDeclaration(Repository repository, long id) {
        Order order = repository.find(id);
        Order other = repository.find(id + 1);
        if (order == null) {
            return;
        }
        order.ship();
        other.ship();
    }

    void extraStatementInBody(Repository repository, long id) {
        Order order = repository.find(id);
        if (order == null) {
            System.out.println("missing " + id);
            return;
        }
        order.ship();
    }

    void withElseBranch(Repository repository, long id) {
        Order order = repository.find(id);
        if (order == null) {
            return;
        } else {
            order.ship();
        }
    }

    void commentInBody(Repository repository, long id) {
        Order order = repository.find(id);
        if (order == null) {
            // nothing to ship
            return;
        }
        order.ship();
    }

    void commentBetweenDeclarationAndGuard(Repository repository, long id) {
        Order order = repository.find(id);
        // an order may be gone
        if (order == null) {
            return;
        }
        order.ship();
    }

    void variableUsedBeforeGuard(Repository repository, long id) {
        Order order = repository.find(id);
        System.out.println(order);
        if (order == null) {
            return;
        }
        order.ship();
    }

    void conditionWithMoreThanTheNullCheck(Repository repository, long id) {
        Order order = repository.find(id);
        if (order == null || id < 0) {
            return;
        }
        order.ship();
    }

    void variableReassignedLater(Repository repository, long id) {
        Order order = repository.find(id);
        if (order == null) {
            return;
        }
        order = repository.find(id + 1);
        order.ship();
    }

    void initializerThatIsNotACallOrAReference(Repository repository, long id) {
        Order order = id > 0 ? repository.find(id) : null;
        if (order == null) {
            return;
        }
        order.ship();
    }

    void insideLambda(Repository repository, List<Long> ids) {
        ids.forEach(id -> {
            Order order = repository.find(id);
            if (order == null) {
                return;
            }
            order.ship();
        });
    }

    void breakOfSwitchIsNotALoopBreak(Repository repository, int kind, long id) {
        switch (kind) {
            case 1:
                Order order = repository.find(id);
                if (order == null) {
                    break;
                }
                order.ship();
                break;
            default:
                break;
        }
    }
}
