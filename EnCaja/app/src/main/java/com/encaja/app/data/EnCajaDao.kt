package com.encaja.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EnCajaDao {

    @Insert suspend fun insertShift(shift: ShiftEntity): Long
    @Insert suspend fun insertSale(sale: SaleEntity): Long
    @Insert suspend fun insertMovement(movement: CashMovementEntity): Long

    @Query("SELECT * FROM shifts WHERE status = 'OPEN' ORDER BY openedAt DESC LIMIT 1")
    fun currentShift(): Flow<ShiftEntity?>

    @Query("SELECT * FROM shifts WHERE id = :id")
    suspend fun shiftById(id: Long): ShiftEntity?

    @Query("SELECT * FROM shifts WHERE openedAt >= :from AND openedAt <= :to ORDER BY openedAt DESC")
    fun shiftsBetween(from: Long, to: Long): Flow<List<ShiftEntity>>

    @Query("SELECT * FROM sales WHERE shiftId = :shiftId ORDER BY timestamp DESC")
    fun sales(shiftId: Long): Flow<List<SaleEntity>>

    @Query("SELECT * FROM sales WHERE shiftId = :shiftId ORDER BY timestamp ASC")
    suspend fun salesOnce(shiftId: Long): List<SaleEntity>

    @Query("SELECT * FROM cash_movements WHERE shiftId = :shiftId ORDER BY timestamp DESC")
    fun movements(shiftId: Long): Flow<List<CashMovementEntity>>

    @Query("SELECT * FROM cash_movements WHERE shiftId = :shiftId ORDER BY timestamp ASC")
    suspend fun movementsOnce(shiftId: Long): List<CashMovementEntity>

    @Query("UPDATE sales SET voided = 1 WHERE id = :id")
    suspend fun voidSale(id: Long)

    @Query("DELETE FROM cash_movements WHERE id = :id")
    suspend fun deleteMovement(id: Long)

    @Query(
        "UPDATE shifts SET closedAt = :closedAt, closingCash = :counted, expectedCash = :expected, " +
            "difference = :difference, note = :note, status = 'CLOSED' WHERE id = :id"
    )
    suspend fun closeShift(
        id: Long,
        closedAt: Long,
        counted: Double,
        expected: Double,
        difference: Double,
        note: String?
    )

    @Query("SELECT shiftId AS shiftId, COALESCE(SUM(amount), 0) AS total FROM sales WHERE voided = 0 GROUP BY shiftId")
    fun salesTotals(): Flow<List<ShiftTotal>>
}
