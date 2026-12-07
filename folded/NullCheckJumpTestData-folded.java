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
        val order = repository.find(id) ?: return
        order.ship();
    }

    void returnVoidWithoutBraces(Repository repository, long id) {
        val order = repository.find(id) ?: return
        order.ship();
    }

    String returnNull(Repository repository, long id) {
        val order = repository.find(id) ?: return null
        return order.label();
    }

    String returnValueFromOptionalOrElseNull(Repository repository, String name) {
        val order = repository.findByName(name) ?: return "unknown"
        return order.label();
    }

    int returnValue(Repository repository, long id) {
        val order = repository.find(id) ?: return -1
        return order.label().length();
    }

    String throwNotFound(Repository repository, long id) {
        val order = repository.find(id) ?: throw new NotFoundException(id)
        return order.label();
    }

    String returnNullAfterFieldRead() {
        val current = cached ?: return null
        return current.label();
    }

    String throwIllegalState(Repository repository, long id) {
        val order = repository.find(id) ?: error("order is missing")
        return order.label();
    }

    void requireParameter(Order order) {
        require(order != null) { "order is required" }
        order.ship();
    }

    void skipMissing(Repository repository, List<Long> ids) {
        for (val id : ids) {
            val order = repository.find(id) ?: continue
            order.ship();
        }
    }

    void stopAtMissing(Repository repository, List<Long> ids) {
        for (val id : ids) {
            val order = repository.find(id) ?: break
            order.ship();
        }
    }

    void fromFieldAndElement(Order[] orders) {
        val current = cached ?: return
        val first = orders[0] ?: return
        current.ship();
        first.ship();
    }

    void parameterAndFieldGuards(Order order, Order other) {
        order ?: return
        other.parent ?: return
        order.ship();
    }

    void guardAfterAnotherDeclaration(Repository repository, long id) {
        val order = repository.find(id);
        val other = repository.find(id + 1);
        order ?: return
        order.ship();
        other.ship();
    }

    void extraStatementInBody(Repository repository, long id) {
        val order = repository.find(id);
        if (order == null) {
            System.out.println("missing " + id);
            return;
        }
        order.ship();
    }

    void withElseBranch(Repository repository, long id) {
        val order = repository.find(id);
        if (order == null) {
            return;
        } else {
            order.ship();
        }
    }

    void commentInBody(Repository repository, long id) {
        val order = repository.find(id);
        if (order == null) {
            // nothing to ship
            return;
        }
        order.ship();
    }

    void commentBetweenDeclarationAndGuard(Repository repository, long id) {
        val order = repository.find(id);
        // an order may be gone
        order ?: return
        order.ship();
    }

    void variableUsedBeforeGuard(Repository repository, long id) {
        val order = repository.find(id);
        System.out.println(order);
        order ?: return
        order.ship();
    }

    void conditionWithMoreThanTheNullCheck(Repository repository, long id) {
        val order = repository.find(id);
        if (order == null || id < 0) return;
        order.ship();
    }

    void variableReassignedLater(Repository repository, long id) {
        var order = repository.find(id);
        order ?: return
        order = repository.find(id + 1);
        order.ship();
    }

    void initializerThatIsNotACallOrAReference(Repository repository, long id) {
        val order = id > 0 ? repository.find(id) : null;
        order ?: return
        order.ship();
    }

    void insideLambda(Repository repository, List<Long> ids) {
        ids.forEach(id -> {
            val order = repository.find(id);
            if (order == null) return;
            order.ship();
        });
    }

    void breakOfSwitchIsNotALoopBreak(Repository repository, int kind, long id) {
        switch (kind) {
            case 1:
                val order = repository.find(id);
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
