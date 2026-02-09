// Generated from KlangParser.g4 by ANTLR 4.13.2

package klang.parse.gen;

import org.antlr.v4.runtime.tree.ParseTreeListener;

/**
 * This interface defines a complete listener for a parse tree produced by
 * {@link KlangParser}.
 */
public interface KlangParserListener extends ParseTreeListener {
	/**
	 * Enter a parse tree produced by {@link KlangParser#program}.
	 * @param ctx the parse tree
	 */
	void enterProgram(KlangParser.ProgramContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#program}.
	 * @param ctx the parse tree
	 */
	void exitProgram(KlangParser.ProgramContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#stmt}.
	 * @param ctx the parse tree
	 */
	void enterStmt(KlangParser.StmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#stmt}.
	 * @param ctx the parse tree
	 */
	void exitStmt(KlangParser.StmtContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#simpleStmt}.
	 * @param ctx the parse tree
	 */
	void enterSimpleStmt(KlangParser.SimpleStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#simpleStmt}.
	 * @param ctx the parse tree
	 */
	void exitSimpleStmt(KlangParser.SimpleStmtContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#compoundStmt}.
	 * @param ctx the parse tree
	 */
	void enterCompoundStmt(KlangParser.CompoundStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#compoundStmt}.
	 * @param ctx the parse tree
	 */
	void exitCompoundStmt(KlangParser.CompoundStmtContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#assignStmt}.
	 * @param ctx the parse tree
	 */
	void enterAssignStmt(KlangParser.AssignStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#assignStmt}.
	 * @param ctx the parse tree
	 */
	void exitAssignStmt(KlangParser.AssignStmtContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#constStmt}.
	 * @param ctx the parse tree
	 */
	void enterConstStmt(KlangParser.ConstStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#constStmt}.
	 * @param ctx the parse tree
	 */
	void exitConstStmt(KlangParser.ConstStmtContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#target}.
	 * @param ctx the parse tree
	 */
	void enterTarget(KlangParser.TargetContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#target}.
	 * @param ctx the parse tree
	 */
	void exitTarget(KlangParser.TargetContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#returnStmt}.
	 * @param ctx the parse tree
	 */
	void enterReturnStmt(KlangParser.ReturnStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#returnStmt}.
	 * @param ctx the parse tree
	 */
	void exitReturnStmt(KlangParser.ReturnStmtContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#breakStmt}.
	 * @param ctx the parse tree
	 */
	void enterBreakStmt(KlangParser.BreakStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#breakStmt}.
	 * @param ctx the parse tree
	 */
	void exitBreakStmt(KlangParser.BreakStmtContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#continueStmt}.
	 * @param ctx the parse tree
	 */
	void enterContinueStmt(KlangParser.ContinueStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#continueStmt}.
	 * @param ctx the parse tree
	 */
	void exitContinueStmt(KlangParser.ContinueStmtContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#ifStmt}.
	 * @param ctx the parse tree
	 */
	void enterIfStmt(KlangParser.IfStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#ifStmt}.
	 * @param ctx the parse tree
	 */
	void exitIfStmt(KlangParser.IfStmtContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#whileStmt}.
	 * @param ctx the parse tree
	 */
	void enterWhileStmt(KlangParser.WhileStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#whileStmt}.
	 * @param ctx the parse tree
	 */
	void exitWhileStmt(KlangParser.WhileStmtContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#forStmt}.
	 * @param ctx the parse tree
	 */
	void enterForStmt(KlangParser.ForStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#forStmt}.
	 * @param ctx the parse tree
	 */
	void exitForStmt(KlangParser.ForStmtContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#funcDef}.
	 * @param ctx the parse tree
	 */
	void enterFuncDef(KlangParser.FuncDefContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#funcDef}.
	 * @param ctx the parse tree
	 */
	void exitFuncDef(KlangParser.FuncDefContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#funcBody}.
	 * @param ctx the parse tree
	 */
	void enterFuncBody(KlangParser.FuncBodyContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#funcBody}.
	 * @param ctx the parse tree
	 */
	void exitFuncBody(KlangParser.FuncBodyContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#inlineReturn}.
	 * @param ctx the parse tree
	 */
	void enterInlineReturn(KlangParser.InlineReturnContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#inlineReturn}.
	 * @param ctx the parse tree
	 */
	void exitInlineReturn(KlangParser.InlineReturnContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#classDef}.
	 * @param ctx the parse tree
	 */
	void enterClassDef(KlangParser.ClassDefContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#classDef}.
	 * @param ctx the parse tree
	 */
	void exitClassDef(KlangParser.ClassDefContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#importStmt}.
	 * @param ctx the parse tree
	 */
	void enterImportStmt(KlangParser.ImportStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#importStmt}.
	 * @param ctx the parse tree
	 */
	void exitImportStmt(KlangParser.ImportStmtContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#importAlias}.
	 * @param ctx the parse tree
	 */
	void enterImportAlias(KlangParser.ImportAliasContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#importAlias}.
	 * @param ctx the parse tree
	 */
	void exitImportAlias(KlangParser.ImportAliasContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#exprStmt}.
	 * @param ctx the parse tree
	 */
	void enterExprStmt(KlangParser.ExprStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#exprStmt}.
	 * @param ctx the parse tree
	 */
	void exitExprStmt(KlangParser.ExprStmtContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterExpr(KlangParser.ExprContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitExpr(KlangParser.ExprContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#logicOr}.
	 * @param ctx the parse tree
	 */
	void enterLogicOr(KlangParser.LogicOrContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#logicOr}.
	 * @param ctx the parse tree
	 */
	void exitLogicOr(KlangParser.LogicOrContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#logicAnd}.
	 * @param ctx the parse tree
	 */
	void enterLogicAnd(KlangParser.LogicAndContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#logicAnd}.
	 * @param ctx the parse tree
	 */
	void exitLogicAnd(KlangParser.LogicAndContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#comparison}.
	 * @param ctx the parse tree
	 */
	void enterComparison(KlangParser.ComparisonContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#comparison}.
	 * @param ctx the parse tree
	 */
	void exitComparison(KlangParser.ComparisonContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#compOp}.
	 * @param ctx the parse tree
	 */
	void enterCompOp(KlangParser.CompOpContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#compOp}.
	 * @param ctx the parse tree
	 */
	void exitCompOp(KlangParser.CompOpContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#add}.
	 * @param ctx the parse tree
	 */
	void enterAdd(KlangParser.AddContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#add}.
	 * @param ctx the parse tree
	 */
	void exitAdd(KlangParser.AddContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#mul}.
	 * @param ctx the parse tree
	 */
	void enterMul(KlangParser.MulContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#mul}.
	 * @param ctx the parse tree
	 */
	void exitMul(KlangParser.MulContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#unary}.
	 * @param ctx the parse tree
	 */
	void enterUnary(KlangParser.UnaryContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#unary}.
	 * @param ctx the parse tree
	 */
	void exitUnary(KlangParser.UnaryContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#postfix}.
	 * @param ctx the parse tree
	 */
	void enterPostfix(KlangParser.PostfixContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#postfix}.
	 * @param ctx the parse tree
	 */
	void exitPostfix(KlangParser.PostfixContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#seedCall}.
	 * @param ctx the parse tree
	 */
	void enterSeedCall(KlangParser.SeedCallContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#seedCall}.
	 * @param ctx the parse tree
	 */
	void exitSeedCall(KlangParser.SeedCallContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#callee}.
	 * @param ctx the parse tree
	 */
	void enterCallee(KlangParser.CalleeContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#callee}.
	 * @param ctx the parse tree
	 */
	void exitCallee(KlangParser.CalleeContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#member}.
	 * @param ctx the parse tree
	 */
	void enterMember(KlangParser.MemberContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#member}.
	 * @param ctx the parse tree
	 */
	void exitMember(KlangParser.MemberContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#attrExpr}.
	 * @param ctx the parse tree
	 */
	void enterAttrExpr(KlangParser.AttrExprContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#attrExpr}.
	 * @param ctx the parse tree
	 */
	void exitAttrExpr(KlangParser.AttrExprContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#primary}.
	 * @param ctx the parse tree
	 */
	void enterPrimary(KlangParser.PrimaryContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#primary}.
	 * @param ctx the parse tree
	 */
	void exitPrimary(KlangParser.PrimaryContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#legacyCtorCall}.
	 * @param ctx the parse tree
	 */
	void enterLegacyCtorCall(KlangParser.LegacyCtorCallContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#legacyCtorCall}.
	 * @param ctx the parse tree
	 */
	void exitLegacyCtorCall(KlangParser.LegacyCtorCallContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#literal}.
	 * @param ctx the parse tree
	 */
	void enterLiteral(KlangParser.LiteralContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#literal}.
	 * @param ctx the parse tree
	 */
	void exitLiteral(KlangParser.LiteralContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#argList}.
	 * @param ctx the parse tree
	 */
	void enterArgList(KlangParser.ArgListContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#argList}.
	 * @param ctx the parse tree
	 */
	void exitArgList(KlangParser.ArgListContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#paramList}.
	 * @param ctx the parse tree
	 */
	void enterParamList(KlangParser.ParamListContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#paramList}.
	 * @param ctx the parse tree
	 */
	void exitParamList(KlangParser.ParamListContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#name}.
	 * @param ctx the parse tree
	 */
	void enterName(KlangParser.NameContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#name}.
	 * @param ctx the parse tree
	 */
	void exitName(KlangParser.NameContext ctx);
	/**
	 * Enter a parse tree produced by {@link KlangParser#suite}.
	 * @param ctx the parse tree
	 */
	void enterSuite(KlangParser.SuiteContext ctx);
	/**
	 * Exit a parse tree produced by {@link KlangParser#suite}.
	 * @param ctx the parse tree
	 */
	void exitSuite(KlangParser.SuiteContext ctx);
}