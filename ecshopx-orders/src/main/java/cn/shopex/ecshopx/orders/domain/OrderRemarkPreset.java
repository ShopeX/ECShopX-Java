package cn.shopex.ecshopx.orders.domain;

import cn.shopex.ecshopx.common.mybatis.metadata.MpField;
import cn.shopex.ecshopx.common.mybatis.metadata.MpId;
import cn.shopex.ecshopx.common.mybatis.metadata.MpIndex;
import cn.shopex.ecshopx.common.mybatis.metadata.MpTable;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("orders_remark_presets")
@MpTable(
		value = "orders_remark_presets",
		comment = "订单备注预设表",
		indexes = {@MpIndex(name = "ix_company_sort", columns = {"company_id", "sort", "id"})})
public class OrderRemarkPreset {

	@TableId(value = "id", type = IdType.AUTO)
	@MpId(value = "id", type = IdType.AUTO, columnType = "bigint", comment = "主键")
	private Long id;

	@TableField("company_id")
	@MpField(value = "company_id", columnType = "bigint", comment = "公司id")
	private Long companyId;

	@TableField("content")
	@MpField(value = "content", columnType = "string", length = 255, defaultValue = "", comment = "默认语言预设内容")
	private String content = "";

	@TableField("sort")
	@MpField(value = "sort", columnType = "integer", defaultValue = "0", comment = "显示顺序，数值越小越靠前")
	private Integer sort = 0;

	@TableField(value = "created_at", fill = FieldFill.INSERT)
	@MpField(value = "created_at", fill = FieldFill.INSERT, comment = "创建时间")
	private LocalDateTime createdAt;

	@TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
	@MpField(value = "updated_at", fill = FieldFill.INSERT_UPDATE, comment = "更新时间")
	private LocalDateTime updatedAt;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getCompanyId() {
		return companyId;
	}

	public void setCompanyId(Long companyId) {
		this.companyId = companyId;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public Integer getSort() {
		return sort;
	}

	public void setSort(Integer sort) {
		this.sort = sort;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}
}