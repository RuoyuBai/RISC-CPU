import chisel3._

object RiscvConstants {
  //opcode
  val R_TYPE = "b0110011".U(7.W)
  val I_TYPE = "b0010011".U(7.W)
  val LOAD   = "b0000011".U(7.W)
  val STORE  = "b0100011".U(7.W)
  val BRANCH = "b1100011".U(7.W)
  val JAL    = "b1101111".U(7.W)
  val JALR   = "b1100111".U(7.W)
  val LUI    = "b0110111".U(7.W)
  val AUIPC  = "b0010111".U(7.W)

  //ALU operation code
  val ALU_ADD  = "b0000".U(4.W)
  val ALU_SUB  = "b1000".U(4.W)
  val ALU_XOR  = "b0100".U(4.W)
  val ALU_OR   = "b0110".U(4.W)
  val ALU_AND  = "b0111".U(4.W)
  val ALU_SLL  = "b0001".U(4.W)
  val ALU_SRL  = "b0101".U(4.W)
  val ALU_SRA  = "b1101".U(4.W)
  val ALU_SLT  = "b0010".U(4.W)
  val ALU_SLTU = "b0011".U(4.W)
}