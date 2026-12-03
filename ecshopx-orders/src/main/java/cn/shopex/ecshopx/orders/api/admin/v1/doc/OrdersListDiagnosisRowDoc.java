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
 * 仅 OpenAPI 文档；订单列表行 diagnosis_data（AdminNormalOrderListRowDecorator.diagnosisToMap:661-694，30 键；
 * 无问诊 → []。类型证据 OrdersDiagnosis 域）。
 */
@Schema(name = "OrdersListDiagnosisRow", description = "问诊单（30 键；无问诊 []）")
public class OrdersListDiagnosisRowDoc {

	@Schema(description = "主键", example = "1")
	public Long id;

	@Schema(description = "订单号（字符串）", example = "202311010001")
	public String order_id;

	@Schema(description = "用户 ID", example = "1")
	public Long user_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "快诊门店 ID", example = "0")
	public Long kuaizhen_store_id;

	@Schema(description = "店铺 ID", example = "0")
	public Long distributor_id;

	@Schema(description = "服务类型", example = "1")
	public Integer service_type;

	@Schema(description = "是否检查", example = "0")
	public Integer is_examine;

	@Schema(description = "是否孕妇", example = "0")
	public Integer is_pregnant_woman;

	@Schema(description = "是否哺乳期", example = "0")
	public Integer is_lactation;

	@Schema(description = "来源（存储拼写 souce_from）", example = "0")
	public Integer souce_from;

	@Schema(description = "用药人姓名", example = "张三")
	public String user_family_name;

	@Schema(description = "用药人身份证号", example = "")
	public String user_family_id_card;

	@Schema(description = "用药人年龄", example = "30")
	public Integer user_family_age;

	@Schema(description = "用药人性别", example = "1")
	public Integer user_family_gender;

	@Schema(description = "用药人手机号", example = "13800000000")
	public String user_family_phone;

	@Schema(description = "与本人关系", example = "0")
	public Integer relationship;

	@Schema(description = "前置 AI 问诊数据 JSON", example = "")
	public String before_ai_data_list;

	@Schema(description = "开方状态", example = "1")
	public Integer prescription_status;

	@Schema(description = "开方拒绝原因", example = "")
	public String prescription_refuse_reason;

	@Schema(description = "定位链接", example = "")
	public String location_url;

	@Schema(description = "问诊状态", example = "1")
	public Integer status;

	@Schema(description = "结束时间（Unix 秒）", example = "0")
	public Integer end_time;

	@Schema(description = "取消时间（Unix 秒）", example = "0")
	public Integer cancel_time;

	@Schema(description = "科室", example = "内科")
	public String doctor_office;

	@Schema(description = "医生姓名", example = "李医生")
	public String doctor_name;

	@Schema(description = "医院名称", example = "示例互联网医院")
	public String hospital_name;

	@Schema(description = "首诊信息 JSON", example = "")
	public String first_visit_list;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
	public Integer updated;
}