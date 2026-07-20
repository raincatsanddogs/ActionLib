package io.github.kituin.actionlib;

import java.util.List;

/**
 * ActionRegisterApi
 *
 * @author kitUIN
 * @date  2024/01/29
 */
public interface IActionRegisterApi {

    /**
     * registerHoverEventAction
     *
     * @return hover event action variants supplied by this entrypoint
     */
    List<HoverEventActionVariant> registerHoverEventAction();
}
