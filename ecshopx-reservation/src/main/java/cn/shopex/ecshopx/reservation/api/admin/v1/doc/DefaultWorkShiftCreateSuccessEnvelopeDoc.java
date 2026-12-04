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


package cn.shopex.ecshopx.reservation.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；新增门店默认排班成功信封（标准 ApiResult，DefaultWorkShiftUpsertService.upsertDefaultWorkShift）。
 * **data 恒 1 键 status，值为回显 Map**（键=defaultData[].name，值={typeId:字符串}）。
 * 副作用：upsert default_work_shift（查无 INSERT / 已有 UPDATE work_shift_data **PHP 序列化整包覆盖**；**无 @Transactional**）+ 操作员日志（失败忽略）。
 * @Activated(routeAlias="shift.default.create")。
 */
@Schema(name = "DefaultWorkShiftCreateSuccessEnvelope")
public class DefaultWorkShiftCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键 status=回显 Map）")
	public DefaultWorkShiftCreateDataDoc data;

	@Schema(name = "DefaultWorkShiftCreateData")
	public static class DefaultWorkShiftCreateDataDoc {

		@Schema(description = "回显（键=星期名，值={typeId 字符串}；键集随请求 defaultData）")
		public DefaultWorkShiftGetRootDoc status;
	}
}
