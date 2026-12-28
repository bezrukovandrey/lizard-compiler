package mincaml.frontend;

import java.util.*;

public class JsonVisitor implements ObjVisitor<String> {
    @Override
    public String visit(Unit e) {
        return "{\"type\":\"Unit\",\"inferred_type\":\"" + type(e) + "\"}";
    }

    @Override
    public String visit(Bool e) {
        return "{\"type\":\"Bool\",\"inferred_type\":\"" + type(e) + "\",\"value\":" + e.b + "}";
    }

    @Override
    public String visit(Int e) {
        return "{\"type\":\"Int\",\"inferred_type\":\"" + type(e) + "\",\"value\":" + e.i + "}";
    }

    @Override
    public String visit(Float e) {
        return "{\"type\":\"Float\",\"inferred_type\":\"" + type(e) + "\",\"value\":" + e.f + "}";
    }

    @Override
    public String visit(Var e) {
        return "{\"type\":\"Var\",\"inferred_type\":\"" + type(e) + "\",\"name\":\"" + e.id + "\"}";
    }

    @Override
    public String visit(LetRec e) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"type\":\"LetRec\",");
        sb.append("\"inferred_type\":\"").append(type(e)).append("\",");
        sb.append("\"name\":\"").append(e.fd.id).append("\",");
        sb.append("\"args\":").append(jsonArgs(e.fd.args)).append(",");
        sb.append("\"fun_body\":").append(e.fd.e.accept(this)).append(",");
        sb.append("\"in\":").append(e.e.accept(this));
        sb.append("}");
        return sb.toString();
    }

    @Override
    public String visit(App e) {
        return "{\"type\":\"App\",\"inferred_type\":\"" + type(e) + "\",\"func\":" + e.e.accept(this) + ",\"args\":" + jsonList(e.es) + "}";
    }

    @Override
    public String visit(Add e) {
        return "{\"type\":\"Add\",\"inferred_type\":\"" + type(e) + "\",\"lhs\":" + e.e1.accept(this) + ",\"rhs\":" + e.e2.accept(this) + "}";
    }

    @Override
    public String visit(Sub e) {
        return "{\"type\":\"Sub\",\"inferred_type\":\"" + type(e) + "\",\"lhs\":" + e.e1.accept(this) + ",\"rhs\":" + e.e2.accept(this) + "}";
    }

    @Override
    public String visit(Neg e) {
        return "{\"type\":\"Neg\",\"inferred_type\":\"" + type(e) + "\",\"expr\":" + e.e.accept(this) + "}";
    }

    @Override
    public String visit(Not e) {
        return "{\"type\":\"Not\",\"inferred_type\":\"" + type(e) + "\",\"expr\":" + e.e.accept(this) + "}";
    }

    @Override
    public String visit(FNeg e) {
        return "{\"type\":\"FNeg\",\"inferred_type\":\"" + type(e) + "\",\"expr\":" + e.e.accept(this) + "}";
    }

    @Override
    public String visit(FAdd e) {
        return "{\"type\":\"FAdd\",\"inferred_type\":\"" + type(e) + "\",\"lhs\":" + e.e1.accept(this) + ",\"rhs\":" + e.e2.accept(this) + "}";
    }

    @Override
    public String visit(FSub e) {
        return "{\"type\":\"FSub\",\"inferred_type\":\"" + type(e) + "\",\"lhs\":" + e.e1.accept(this) + ",\"rhs\":" + e.e2.accept(this) + "}";
    }

    @Override
    public String visit(FMul e) {
        return "{\"type\":\"FMul\",\"inferred_type\":\"" + type(e) + "\",\"lhs\":" + e.e1.accept(this) + ",\"rhs\":" + e.e2.accept(this) + "}";
    }

    @Override
    public String visit(FDiv e) {
        return "{\"type\":\"FDiv\",\"inferred_type\":\"" + type(e) + "\",\"lhs\":" + e.e1.accept(this) + ",\"rhs\":" + e.e2.accept(this) + "}";
    }

    @Override
    public String visit(Eq e) {
        return "{\"type\":\"Eq\",\"inferred_type\":\"" + type(e) + "\",\"lhs\":" + e.e1.accept(this) + ",\"rhs\":" + e.e2.accept(this) + "}";
    }

    @Override
    public String visit(LE e) {
        return "{\"type\":\"LE\",\"inferred_type\":\"" + type(e) + "\",\"lhs\":" + e.e1.accept(this) + ",\"rhs\":" + e.e2.accept(this) + "}";
    }

    @Override
    public String visit(If e) {
        return "{\"type\":\"If\",\"inferred_type\":\"" + type(e) + "\",\"cond\":" + e.e1.accept(this) + ",\"then\":" + e.e2.accept(this) + ",\"else\":" + e.e3.accept(this) + "}";
    }

    @Override
    public String visit(Let e) {
        return "{\"type\":\"Let\",\"inferred_type\":\"" + type(e) + "\",\"name\":\"" + e.id + "\",\"value\":" + e.e1.accept(this) + ",\"body\":" + e.e2.accept(this) + "}";
    }

    @Override
    public String visit(Tuple e) {
        return "{\"type\":\"Tuple\",\"inferred_type\":\"" + type(e) + "\",\"elements\":" + jsonList(e.es) + "}";
    }

    @Override
    public String visit(LetTuple e) {
        return "{\"type\":\"LetTuple\",\"inferred_type\":\"" + type(e) + "\",\"names\":" + jsonArgs(e.ids) + ",\"value\":" + e.e1.accept(this) + ",\"body\":" + e.e2.accept(this) + "}";
    }

    @Override
    public String visit(Array e) {
        return "{\"type\":\"Array\",\"inferred_type\":\"" + type(e) + "\",\"size\":" + e.e1.accept(this) + ",\"init\":" + e.e2.accept(this) + "}";
    }

    @Override
    public String visit(Get e) {
        return "{\"type\":\"Get\",\"inferred_type\":\"" + type(e) + "\",\"array\":" + e.e1.accept(this) + ",\"index\":" + e.e2.accept(this) + "}";
    }

    @Override
    public String visit(Put e) {
        return "{\"type\":\"Put\",\"inferred_type\":\"" + type(e) + "\",\"array\":" + e.e1.accept(this) + ",\"index\":" + e.e2.accept(this) + ",\"value\":" + e.e3.accept(this) + "}";
    }

    private String jsonArgs(List<Id> args) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < args.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(args.get(i)).append("\"");
        }
        sb.append("]");
        return sb.toString();
    }

    private String jsonList(List<? extends Exp> es) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < es.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(es.get(i).accept(this));
        }
        sb.append("]");
        return sb.toString();
    }

    private String type(Exp e) {
        return mincaml.typing.TypeChecker.instantiate(e.getType()).toString();
    }
}
