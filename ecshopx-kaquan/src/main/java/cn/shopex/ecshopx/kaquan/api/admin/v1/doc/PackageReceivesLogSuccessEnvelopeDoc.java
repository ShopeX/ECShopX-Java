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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；卡券包领取日志成功信封（标准 ApiResult，PackageController.getPackageReceivesLog）。
 * data 固定 2 键：list/count；count 为 MyBatis-Plus 分页 total（company_id+package_id+receive_status=2）。
 * 包不存在不报错（无 Resource 校验）→ list=[]。只读；不回显 datapass_block。
 */
@Schema(name = "PackageReceivesLogSuccessEnvelope")
public class PackageReceivesLogSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "领取日志分页数据")
	public PackageReceivesLogDataDoc data;

	@Schema(name = "PackageReceivesLogData")
	public static class PackageReceivesLogDataDoc {

		@Schema(description = "领取日志行（当前页；无记录时空数组）")
		public List<PackageReceivesLogRowDoc> list;

		@Schema(description = "成功领取记录总数（receive_status=2，分页 total）", example = "1")
		public Long count;
	}
}