package implementations;

/**
 * A single node in a doubly linked list (DLL), used as the building block
 * for {@link MyDLL} in CPRG 304 at SAIT.
 * <p>
 * Each node stores a {@link String} element and maintains two directional
 * references: a predecessor ({@code pred}) pointing to the node immediately
 * before it in the chain, and a successor ({@code succ}) pointing to the
 * node immediately after it. A {@code null} predecessor indicates the node
 * is the head of the list; a {@code null} successor indicates it is the tail.
 * </p>
 *
 * <p><strong>Design Note – String-Specific Implementation:</strong><br>
 * This class is intentionally designed to store {@link String} elements only.
 * A fully reusable, type-safe design would use Java generics (e.g.,
 * {@code DLLNode<E>}), allowing any object type to be stored in the node.
 * Generic programming is outside the scope of CPRG 304 and has therefore
 * been omitted. All element fields, parameters, and return types are fixed
 * as {@link String} throughout this class and its usages.
 * </p>
 */
public class MyDLLNode
{

	private String element;
	private MyDLLNode pred;
	private MyDLLNode succ;
	
	/**
	 * Creates a node with the given element 
	 * 
	 * @param element The String stored in the node
	 */
	public MyDLLNode(String element) {
		this.element = element;
		this.pred = null;
		this.succ = null;
	}
	
	/**
	 * Creates a node with an element and links
	 * to the previous and next nodes.
	 * 
	 * @param element The String stored in the node
	 * @param pred The previous node
	 * @param succ The next node
	 */
	public MyDLLNode(String element, MyDLLNode pred, MyDLLNode succ) {
		this.element = element;
		this.pred = pred;
		this.succ = succ;
	}
	
	/**
	 * Gets the element stored in the node
	 * 
	 * @return The String stored in the node
	 */
	public String getElement() {
		return element;
	}
	
	/**
	 * Updates the element stored in the node
	 * 
	 * @param element The new String to store
	 */
	public void setElement(String element) {
		this.element = element;
	}
	
	/**
	 * Gets the previous node
	 * 
	 * @return The previous node
	 */
	public MyDLLNode getPred() {
		return pred;
	}
	
	/**
	 * Updates the reference to the previous node
	 * 
	 * @param pred The new previous node
	 */
	public void setPred(MyDLLNode pred) {
		this.pred = pred;
	}
	
	/**
	 * Gets the node
	 * 
	 * @return The next node
	 */
	public MyDLLNode getSucc() {
		return succ;
	}
	
	/**
	 * Updates the reference to the next node
	 * 
	 * @param succ The new next node
	 */
	public void setSucc(MyDLLNode succ) {
		this.succ = succ;
	}
}
