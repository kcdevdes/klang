// Generated from KlangParser.g4 by ANTLR 4.13.2

package klang.parse.gen;

import org.antlr.v4.runtime.tree.ParseTreeVisitor;

/**
 * This interface defines a complete generic visitor for a parse tree produced
 * by {@link KlangParser}.
 *
 * @param <T> The return type of the visit operation. Use {@link Void} for
 * operations with no return type.
 */
public interface KlangParserVisitor<T> extends ParseTreeVisitor<T> {
	/**
	 * Visit a parse tree produced by {@link KlangParser#program}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProgram(KlangParser.ProgramContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#stmt}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitStmt(KlangParser.StmtContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#simpleStmt}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSimpleStmt(KlangParser.SimpleStmtContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#compoundStmt}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCompoundStmt(KlangParser.CompoundStmtContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#assignStmt}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAssignStmt(KlangParser.AssignStmtContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#constStmt}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitConstStmt(KlangParser.ConstStmtContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#target}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTarget(KlangParser.TargetContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#returnStmt}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitReturnStmt(KlangParser.ReturnStmtContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#breakStmt}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitBreakStmt(KlangParser.BreakStmtContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#continueStmt}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitContinueStmt(KlangParser.ContinueStmtContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#ifStmt}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitIfStmt(KlangParser.IfStmtContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#whileStmt}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitWhileStmt(KlangParser.WhileStmtContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#forStmt}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitForStmt(KlangParser.ForStmtContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#funcDef}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFuncDef(KlangParser.FuncDefContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#funcBody}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFuncBody(KlangParser.FuncBodyContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#inlineReturn}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitInlineReturn(KlangParser.InlineReturnContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#classDef}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitClassDef(KlangParser.ClassDefContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#importStmt}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitImportStmt(KlangParser.ImportStmtContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#importAlias}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitImportAlias(KlangParser.ImportAliasContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#exprStmt}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExprStmt(KlangParser.ExprStmtContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExpr(KlangParser.ExprContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#logicOr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLogicOr(KlangParser.LogicOrContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#logicAnd}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLogicAnd(KlangParser.LogicAndContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#comparison}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitComparison(KlangParser.ComparisonContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#compOp}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCompOp(KlangParser.CompOpContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#add}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAdd(KlangParser.AddContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#mul}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMul(KlangParser.MulContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#unary}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitUnary(KlangParser.UnaryContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#postfix}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPostfix(KlangParser.PostfixContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#seedCall}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSeedCall(KlangParser.SeedCallContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#callee}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCallee(KlangParser.CalleeContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#member}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMember(KlangParser.MemberContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#attrExpr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAttrExpr(KlangParser.AttrExprContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#primary}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPrimary(KlangParser.PrimaryContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#legacyCtorCall}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLegacyCtorCall(KlangParser.LegacyCtorCallContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#literal}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLiteral(KlangParser.LiteralContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#argList}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitArgList(KlangParser.ArgListContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#paramList}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitParamList(KlangParser.ParamListContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#name}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitName(KlangParser.NameContext ctx);
	/**
	 * Visit a parse tree produced by {@link KlangParser#suite}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSuite(KlangParser.SuiteContext ctx);
}