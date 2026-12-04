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


package cn.shopex.ecshopx.selfservice.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取指定会员最近体测记录成功信封（标准 ApiResult，UserDailyRecordPersonalRecordService.getUserPersonalRecord）。
 * data 恒 2 键：list（全部字段聚合）+ keyindex（**key_index 宽松 truthy 子集**——bool true/非 0 数字/非空非 0 字符串）。
 * **user_id 缺失/0/非数字 → 空双数组**；form_type 非 physical / Redis 无 temp_id → 空。
 * day 为返回记录条数上限（缺省 5，非数字 → 5；负数钳 0）；record_date ≤ timeChoosed（yyyyMMdd；缺省/0/undefined/非法 → 今天，系统时区）。只读。
 * @Activated(routeAlias="selfhelp.physical.userlist")。
 */
@Schema(name = "SelfservicePhysicalUserDataSuccessEnvelope")
public class SelfservicePhysicalUserDataSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 2 键）")
	public SelfservicePhysicalUserDataDataDoc data;

	@Schema(name = "SelfservicePhysicalUserDataData")
	public static class SelfservicePhysicalUserDataDataDoc {

		@Schema(description = "全部字段聚合数组（3+2 键；空 []）")
		public java.util.List<SelfservicePhysicalUserDataFieldRowDoc> list;

		@Schema(description = "key_index truthy 字段子集（同构；空 []）")
		public java.util.List<SelfservicePhysicalUserDataFieldRowDoc> keyindex;
	}
}
