package mincaml.typing;
import java.util.*;

import mincaml.frontend.Exp;
import mincaml.frontend.Id;

public class TypeChecker {
    
    public static Map<String, Type> createPredefEnv() {
        Map<String, Type> env = new HashMap<>();
        env.put("print_int", new TFun(List.of(Type.TInt), Type.TUnit));
        env.put("int_of_float", new TFun(List.of(Type.TFloat), Type.TInt));
        env.put("truncate", new TFun(List.of(Type.TFloat), Type.TInt));
        env.put("float_of_int", new TFun(List.of(Type.TInt), Type.TFloat));
        env.put("sin", new TFun(List.of(Type.TFloat), Type.TFloat));
        env.put("cos", new TFun(List.of(Type.TFloat), Type.TFloat));
        env.put("sqrt", new TFun(List.of(Type.TFloat), Type.TFloat));
        env.put("abs_float", new TFun(List.of(Type.TFloat), Type.TFloat));
        return env;
    }

    public static Type infer(Exp program) throws TypeCheckError {
        TypeSolver solver = new TypeSolver();
        Map<String, Type> env = createPredefEnv();
        TypeInferenceVisitor visitor = new TypeInferenceVisitor(env, solver);

        try {
            Type resultType = program.accept(visitor);
            solver.solve();
            return instantiate(resultType);
            
        } catch (RuntimeException e) {
             if (e.getMessage() != null && e.getMessage().startsWith("Type Error:")) {
                 throw new TypeCheckError(e.getMessage().replace("Type Error: ", ""), -1, -1);
             }
             throw e;
        }
    }

    public static Type instantiate(Type t) {
        if (t instanceof TVar v) {
            if (v.link != null) {
                return instantiate(v.link);
            }
            return v;
        }

        if (t instanceof TFun f) {
            List<Type> cleanArgs = new ArrayList<>();
            for (Type arg : f.args) {
                cleanArgs.add(instantiate(arg));
            }
            Type cleanRet = instantiate(f.ret);
            return new TFun(cleanArgs, cleanRet);
        }

        if (t instanceof TTuple tup) {
            List<Type> cleanElems = new ArrayList<>();
            for (Type elem : tup.elems) {
                cleanElems.add(instantiate(elem));
            }
            return new TTuple(cleanElems);
        }

        if (t instanceof TArray arr) {
            return new TArray(instantiate(arr.elem));
        }

        return t;
    }
}
