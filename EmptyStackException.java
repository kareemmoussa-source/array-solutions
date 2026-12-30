/**
   Defines the Exception for an Empty stack
   Thrown by methods in the Stack class to indicate that the stack is empty
*/
public class EmptyStackException extends RuntimeException
{
   private static final long serialVersionUID = 1L;

   public EmptyStackException()
   {
   }

   public EmptyStackException(String err)
   {
      super(err);
   }
}
