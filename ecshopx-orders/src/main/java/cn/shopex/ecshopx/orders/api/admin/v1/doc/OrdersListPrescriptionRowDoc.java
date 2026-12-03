/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；订单列表行 prescription_data（AdminNormalOrderListRowDecorator.prescriptionToMap:608-647，37 键；
 * 无处方 → []。类型证据 OrdersPrescription 域）。
 */
@Schema(name = "OrdersListPrescriptionRow", description = "处方单（37 键；无处方 []）")
public class OrdersListPrescriptionRowDoc {

	@Schema(description = "主键", example = "1")
	public Long id;

	@Schema(description = "订单号（字符串）", example = "202311010001")
	public String order_id;

	@Schema(description = "问诊单 ID", example = "1")
	public Long diagnosis_id;

	@Schema(description = "用户 ID", example = "1")
	public Long user_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "店铺 ID", example = "0")
	public Long distributor_id;

	@Schema(description = "处方 ID", example = "1")
	public Long prescription_id;

	@Schema(description = "医院名称", example = "示例互联网医院")
	public String hospital_name;

	@Schema(description = "快诊门店 ID", example = "0")
	public Long kuaizhen_store_id;

	@Schema(description = "快诊门店名称", example = "")
	public String kuaizhen_store_name;

	@Schema(description = "快诊问诊 ID", example = "0")
	public Long kuaizhen_diagnosis_id;

	@Schema(description = "医生签名时间（Unix 秒）", example = "1700000000")
	public Long doctor_sign_time;

	@Schema(description = "科室", example = "内科")
	public String doctor_office;

	@Schema(description = "医生 ID", example = "1")
	public Long doctor_id;

	@Schema(description = "医生姓名", example = "李医生")
	public String doctor_name;

	@Schema(description = "用药人姓名", example = "张三")
	public String user_family_name;

	@Schema(description = "用药人手机号", example = "13800000000")
	public String user_family_phone;

	@Schema(description = "用药人年龄", example = "30")
	public Integer user_family_age;

	@Schema(description = "用药人性别", example = "1")
	public Integer user_family_gender;

	@Schema(description = "用药人身份证号", example = "")
	public String user_family_id_card;

	@Schema(description = "疾病标签", example = "")
	public String tags;

	@Schema(description = "处方状态：1 有效", example = "1")
	public Integer status;

	@Schema(description = "备忘", example = "")
	public String memo;

	@Schema(description = "备注", example = "")
	public String remarks;

	@Schema(description = "原因", example = "")
	public String reason;

	@Schema(description = "处方文件路径", example = "")
	public String dst_file_path;

	@Schema(description = "处方流水号", example = "")
	public String serial_no;

	@Schema(description = "药品清单（存储 JSON 解码数组；空白/解码失败 → 原字符串）", example = "[]")
	public Object drug_rsp_list;

	@Schema(description = "审核状态：1 待审核 / 3 驳回", example = "2")
	public Integer audit_status;

	@Schema(description = "审核时间（Unix 秒）", example = "1700000000")
	public Integer audit_time;

	@Schema(description = "审核意见", example = "")
	public String audit_reason;

	@Schema(description = "审核药师姓名", example = "")
	public String audit_apothecary_name;

	@Schema(description = "是否删除：0/1", example = "0")
	public Integer is_deleted;

	@Schema(description = "删除时间（Unix 秒）", example = "0")
	public Integer delete_time;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
	public Integer updated;
}