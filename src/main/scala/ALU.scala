import chisel3._
import chisel3.util._
import RiscvConstants._

class ALU extends Module {
  val io = IO(new Bundle {
    val alu_op = Input(UInt(4.W))
    val operand_a = Input(UInt(32.W))
    val operand_b = Input(UInt(32.W))
    val result = Output(UInt(32.W))
  })

  io.result := 0.U(32.W)
  switch(io.alu_op) {
    is(ALU_ADD)  { io.result := io.operand_a + io.operand_b }
    is(ALU_SUB)  { io.result := io.operand_a - io.operand_b }
    is(ALU_SLL)  { io.result := io.operand_a << io.operand_b(4, 0) }
    is(ALU_SLT)  { io.result := Cat(0.U(31.W), io.operand_a.asSInt < io.operand_b.asSInt) }
    is(ALU_SLTU) { io.result := Cat(0.U(31.W), io.operand_a < io.operand_b) }
    is(ALU_XOR)  { io.result := io.operand_a ^ io.operand_b }
    is(ALU_SRL)  { io.result := io.operand_a >> io.operand_b(4, 0) }
    is(ALU_SRA)  { io.result := (io.operand_a.asSInt >> io.operand_b(4, 0)).asUInt }
    is(ALU_OR)   { io.result := io.operand_a | io.operand_b }
    is(ALU_AND)  { io.result := io.operand_a & io.operand_b }
  }
}
