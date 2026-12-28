import { access } from "../../access";
import { Retry } from "../../retry";
import { Workstation } from "../../operations/workstation";

export default async function Page() {
  const user=await access("cozinha");
  return user?<Workstation area="cozinha" user={user}/>:<Retry/>;
}
